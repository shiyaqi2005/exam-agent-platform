import os
import pickle
from pathlib import Path
from typing import Dict, List, Optional

import faiss
import numpy as np
import requests
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field


class ChunkPayload(BaseModel):
    chunkId: str
    userId: int
    courseId: int
    fileId: int
    chapterId: Optional[int] = None
    contentType: str
    title: Optional[str] = None
    chapterTitle: Optional[str] = None
    pageNo: Optional[int] = None
    slideNo: Optional[int] = None
    content: str
    ocrText: Optional[str] = None
    caption: Optional[str] = None


class ReplaceFileChunksRequest(BaseModel):
    fileId: int
    chunks: List[ChunkPayload]


class SearchRequest(BaseModel):
    query: str
    topK: int = Field(default=8, ge=1)
    userId: Optional[int] = None
    courseId: Optional[int] = None
    fileId: Optional[int] = None
    contentTypes: Optional[List[str]] = None


class SearchHit(BaseModel):
    chunkId: str
    score: float


class SearchResponse(BaseModel):
    hits: List[SearchHit]


class RetrievalStore:
    def __init__(self) -> None:
        self.index_path = Path(os.getenv("INDEX_STORE_PATH", "/data/retrieval_store.pkl"))
        self.embedding_base_url = self._normalize_embedding_base_url(os.environ["EMBEDDING_API_BASE_URL"])
        self.embedding_api_key = os.environ["EMBEDDING_API_KEY"]
        self.embedding_model = os.environ["EMBEDDING_MODEL"]
        self.timeout_seconds = float(os.getenv("EMBEDDING_TIMEOUT_SECONDS", "30"))
        self.records: Dict[str, dict] = {}
        self.index: Optional[faiss.IndexFlatIP] = None
        self.chunk_ids: List[str] = []
        self.dimension: Optional[int] = None
        self._load()

    def replace_file_chunks(self, file_id: int, chunks: List[ChunkPayload]) -> None:
        for chunk_id, record in list(self.records.items()):
            if record["fileId"] == file_id:
                del self.records[chunk_id]

        if chunks:
            embeddings = self._embed_texts([self._build_embedding_text(chunk) for chunk in chunks])
            for chunk, embedding in zip(chunks, embeddings):
                record = chunk.model_dump()
                record["embedding"] = embedding
                self.records[chunk.chunkId] = record

        self._rebuild_index()
        self._save()

    def search(self, request: SearchRequest) -> SearchResponse:
        if self.index is None or self.index.ntotal == 0:
            return SearchResponse(hits=[])

        query_vector = self._embed_texts([request.query])[0]
        query_array = np.array([query_vector], dtype=np.float32)
        faiss.normalize_L2(query_array)

        max_candidates = min(max(request.topK * 10, request.topK), len(self.chunk_ids))
        scores, positions = self.index.search(query_array, max_candidates)

        hits: List[SearchHit] = []
        for score, position in zip(scores[0], positions[0]):
            if position == -1:
                continue
            chunk_id = self.chunk_ids[position]
            record = self.records.get(chunk_id)
            if record is None or not self._matches_filters(record, request):
                continue
            hits.append(SearchHit(chunkId=chunk_id, score=float(score)))
            if len(hits) >= request.topK:
                break
        return SearchResponse(hits=hits)

    def _matches_filters(self, record: dict, request: SearchRequest) -> bool:
        if request.userId is not None and record["userId"] != request.userId:
            return False
        if request.courseId is not None and record["courseId"] != request.courseId:
            return False
        if request.fileId is not None and record["fileId"] != request.fileId:
            return False
        if request.contentTypes and record["contentType"] not in request.contentTypes:
            return False
        return True

    def _build_embedding_text(self, chunk: ChunkPayload) -> str:
        parts = [
            chunk.title or "",
            chunk.chapterTitle or "",
            chunk.content or "",
            chunk.ocrText or "",
            chunk.caption or "",
        ]
        return "\n".join(part for part in parts if part)

    def _embed_texts(self, texts: List[str]) -> List[List[float]]:
        response = requests.post(
            f"{self.embedding_base_url}/embeddings",
            headers={
                "Authorization": f"Bearer {self.embedding_api_key}",
                "Content-Type": "application/json",
            },
            json={"model": self.embedding_model, "input": texts},
            timeout=self.timeout_seconds,
        )
        if response.status_code >= 400:
            raise HTTPException(status_code=503, detail=f"Embedding API failed: {response.text}")
        payload = response.json()
        return [item["embedding"] for item in payload["data"]]

    def _normalize_embedding_base_url(self, base_url: str) -> str:
        normalized = base_url.rstrip("/")
        if normalized.endswith("/v1"):
            return normalized
        return f"{normalized}/v1"

    def _rebuild_index(self) -> None:
        self.chunk_ids = list(self.records.keys())
        if not self.chunk_ids:
            self.index = None
            self.dimension = None
            return

        vectors = np.array([self.records[chunk_id]["embedding"] for chunk_id in self.chunk_ids], dtype=np.float32)
        faiss.normalize_L2(vectors)
        self.dimension = vectors.shape[1]
        self.index = faiss.IndexFlatIP(self.dimension)
        self.index.add(vectors)

    def _save(self) -> None:
        self.index_path.parent.mkdir(parents=True, exist_ok=True)
        with self.index_path.open("wb") as file:
            pickle.dump({"records": self.records}, file)

    def _load(self) -> None:
        if not self.index_path.exists():
            return
        with self.index_path.open("rb") as file:
            payload = pickle.load(file)
        self.records = payload.get("records", {})
        self._rebuild_index()


app = FastAPI(title="Exam Agent Retrieval Service", version="0.1.0")
store = RetrievalStore()


@app.get("/health")
def health() -> dict:
    return {"status": "ok", "chunkCount": len(store.records)}


@app.post("/files/replace")
def replace_file_chunks(request: ReplaceFileChunksRequest) -> dict:
    store.replace_file_chunks(request.fileId, request.chunks)
    return {"success": True, "chunkCount": len(request.chunks)}


@app.post("/search", response_model=SearchResponse)
def search(request: SearchRequest) -> SearchResponse:
    return store.search(request)
