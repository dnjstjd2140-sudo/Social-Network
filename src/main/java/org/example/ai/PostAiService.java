package org.example.ai;

import lombok.RequiredArgsConstructor;
import org.example.post.Post;
import org.example.post.PostRepository;
import org.example.post.PostResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostAiService {

    private final ChatClient chatClient;
    private final PostRepository postRepository;

    // 자연어 쿼리로 관련 게시글 AI 검색
    public String smartSearch(String userQuery) {
        List<PostResponse> posts = postRepository.findAll().stream()
                .map(PostResponse::from)
                .toList();

        if (posts.isEmpty()) {
            return "게시글이 없습니다.";
        }

        String postsContext = posts.stream()
                .map(p -> String.format("[ID:%d] 제목: %s | 작성자: %s | 내용: %s",
                        p.id(), p.title(), p.author(), p.content()))
                .collect(Collectors.joining("\n"));

        return chatClient.prompt()
                .user(u -> u.text("""
                        다음은 소셜 네트워크의 게시글 목록입니다:

                        {posts}

                        사용자 요청: {query}

                        위 게시글들 중 사용자 요청과 관련된 게시글을 찾아 이유와 함께 설명해주세요.
                        관련 게시글의 ID와 제목을 명확히 표시해주세요.
                        """)
                        .param("posts", postsContext)
                        .param("query", userQuery))
                .call()
                .content();
    }

    // 특정 게시글 AI 요약
    public String summarize(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다: " + postId));

        return chatClient.prompt()
                .user(u -> u.text("""
                        다음 게시글을 2~3문장으로 요약해주세요.

                        제목: {title}
                        내용: {content}
                        """)
                        .param("title", post.getTitle())
                        .param("content", post.getContent() != null ? post.getContent() : "(내용 없음)"))
                .call()
                .content();
    }

    // 현재 게시글 기반 유사 게시글 추천
    public String recommend(Long postId) {
        Post current = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다: " + postId));

        List<PostResponse> others = postRepository.findAll().stream()
                .filter(p -> !p.getId().equals(postId))
                .map(PostResponse::from)
                .toList();

        if (others.isEmpty()) {
            return "추천할 다른 게시글이 없습니다.";
        }

        String othersContext = others.stream()
                .map(p -> String.format("[ID:%d] 제목: %s | 내용: %s",
                        p.id(), p.title(), p.content()))
                .collect(Collectors.joining("\n"));

        return chatClient.prompt()
                .user(u -> u.text("""
                        현재 보고 있는 게시글:
                        제목: {currentTitle}
                        내용: {currentContent}

                        다른 게시글 목록:
                        {others}

                        현재 게시글과 관련성이 높은 게시글을 최대 3개 추천하고, 각각의 추천 이유를 설명해주세요.
                        """)
                        .param("currentTitle", current.getTitle())
                        .param("currentContent", current.getContent() != null ? current.getContent() : "(내용 없음)")
                        .param("others", othersContext))
                .call()
                .content();
    }

    // 게시글 태그 자동 생성
    public String generateTags(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("게시글을 찾을 수 없습니다: " + postId));

        return chatClient.prompt()
                .user(u -> u.text("""
                        다음 게시글의 핵심 태그를 5개 이하로 생성해주세요.
                        태그는 쉼표로 구분하고, '#태그명' 형식으로 작성해주세요.

                        제목: {title}
                        내용: {content}
                        """)
                        .param("title", post.getTitle())
                        .param("content", post.getContent() != null ? post.getContent() : "(내용 없음)"))
                .call()
                .content();
    }
}
