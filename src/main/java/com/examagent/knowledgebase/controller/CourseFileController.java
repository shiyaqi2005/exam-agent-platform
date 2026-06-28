package com.examagent.knowledgebase.controller;

import com.examagent.common.response.ApiResponse;
import com.examagent.common.security.AuthenticatedUser;
import com.examagent.knowledgebase.service.CourseFileService;
import com.examagent.knowledgebase.service.DocumentParseQueryService;
import com.examagent.knowledgebase.vo.CourseFileResponse;
import com.examagent.knowledgebase.vo.DocumentChunkResponse;
import com.examagent.knowledgebase.vo.DocumentImageResponse;
import com.examagent.knowledgebase.vo.DocumentSectionResponse;
import com.examagent.knowledgebase.vo.DocumentTableResponse;
import com.examagent.knowledgebase.vo.FileParseTaskResponse;
import com.examagent.knowledgebase.vo.RetrievalIndexSyncLogResponse;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping
public class CourseFileController {

    private final CourseFileService courseFileService;
    private final DocumentParseQueryService documentParseQueryService;

    public CourseFileController(CourseFileService courseFileService,
                                DocumentParseQueryService documentParseQueryService) {
        this.courseFileService = courseFileService;
        this.documentParseQueryService = documentParseQueryService;
    }

    @PostMapping(path = "/api/courses/{courseId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<CourseFileResponse> upload(@AuthenticationPrincipal AuthenticatedUser user,
                                                  @PathVariable Long courseId,
                                                  @RequestParam("file") MultipartFile file) {
        return ApiResponse.success(courseFileService.upload(user.id(), courseId, file));
    }

    @GetMapping("/api/courses/{courseId}/files")
    public ApiResponse<List<CourseFileResponse>> listFiles(@AuthenticationPrincipal AuthenticatedUser user,
                                                           @PathVariable Long courseId) {
        return ApiResponse.success(courseFileService.listByCourse(user.id(), courseId));
    }

    @GetMapping("/api/courses/{courseId}/chunks")
    public ApiResponse<List<DocumentChunkResponse>> listChunks(@AuthenticationPrincipal AuthenticatedUser user,
                                                               @PathVariable Long courseId) {
        return ApiResponse.success(documentParseQueryService.listChunks(user.id(), courseId));
    }

    @GetMapping("/api/files/{fileId}")
    public ApiResponse<CourseFileResponse> getFile(@AuthenticationPrincipal AuthenticatedUser user,
                                                   @PathVariable Long fileId) {
        return ApiResponse.success(courseFileService.getFile(user.id(), fileId));
    }

    @GetMapping("/api/files/{fileId}/parse-task")
    public ApiResponse<FileParseTaskResponse> getLatestParseTask(@AuthenticationPrincipal AuthenticatedUser user,
                                                                 @PathVariable Long fileId) {
        return ApiResponse.success(courseFileService.getLatestParseTask(user.id(), fileId));
    }

    @PostMapping("/api/files/{fileId}/reparse")
    public ApiResponse<FileParseTaskResponse> reparse(@AuthenticationPrincipal AuthenticatedUser user,
                                                      @PathVariable Long fileId) {
        return ApiResponse.success(courseFileService.reparse(user.id(), fileId));
    }

    @GetMapping("/api/files/{fileId}/sections")
    public ApiResponse<List<DocumentSectionResponse>> listSections(@AuthenticationPrincipal AuthenticatedUser user,
                                                                   @PathVariable Long fileId) {
        return ApiResponse.success(documentParseQueryService.listSections(user.id(), fileId));
    }

    @GetMapping("/api/files/{fileId}/images")
    public ApiResponse<List<DocumentImageResponse>> listImages(@AuthenticationPrincipal AuthenticatedUser user,
                                                               @PathVariable Long fileId) {
        return ApiResponse.success(documentParseQueryService.listImages(user.id(), fileId));
    }

    @GetMapping("/api/files/{fileId}/tables")
    public ApiResponse<List<DocumentTableResponse>> listTables(@AuthenticationPrincipal AuthenticatedUser user,
                                                               @PathVariable Long fileId) {
        return ApiResponse.success(documentParseQueryService.listTables(user.id(), fileId));
    }

    @GetMapping("/api/files/{fileId}/retrieval-sync")
    public ApiResponse<RetrievalIndexSyncLogResponse> getRetrievalSync(@AuthenticationPrincipal AuthenticatedUser user,
                                                                       @PathVariable Long fileId) {
        return ApiResponse.success(documentParseQueryService.getLatestSyncLog(user.id(), fileId));
    }
}
