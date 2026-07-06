package org.example.ai;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final PostAiService postAiService;

    // 자연어로 게시글 검색 (예: "스프링 관련 글", "오늘 올라온 재미있는 글")
    @GetMapping("/search")
    public ResponseEntity<Map<String, String>> smartSearch(@RequestParam String query) {
        return ResponseEntity.ok(Map.of("result", postAiService.smartSearch(query)));
    }

    // 게시글 AI 요약
    @GetMapping("/summarize/{postId}")
    public ResponseEntity<Map<String, String>> summarize(@PathVariable Long postId) {
        return ResponseEntity.ok(Map.of("summary", postAiService.summarize(postId)));
    }

    // 유사 게시글 추천
    @GetMapping("/recommend/{postId}")
    public ResponseEntity<Map<String, String>> recommend(@PathVariable Long postId) {
        return ResponseEntity.ok(Map.of("recommendations", postAiService.recommend(postId)));
    }

    // 게시글 태그 자동 생성
    @GetMapping("/tags/{postId}")
    public ResponseEntity<Map<String, String>> generateTags(@PathVariable Long postId) {
        return ResponseEntity.ok(Map.of("tags", postAiService.generateTags(postId)));
    }
}
