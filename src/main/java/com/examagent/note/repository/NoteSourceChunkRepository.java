package com.examagent.note.repository;

import com.examagent.note.entity.NoteSourceChunk;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteSourceChunkRepository extends JpaRepository<NoteSourceChunk, Long> {

    @EntityGraph(attributePaths = {"chunk", "chunk.file", "chunk.course", "noteVersion"})
    List<NoteSourceChunk> findByNoteVersionIdOrderByRankNoAsc(Long noteVersionId);
}
