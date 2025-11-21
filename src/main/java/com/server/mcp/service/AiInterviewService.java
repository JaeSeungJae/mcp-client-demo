package com.server.mcp.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AiInterviewService {

    private final ChatClient chatClient;
    private final ToolCallbackProvider toolCallbackProvider;

    public void generateQuestions(Long interviewId, Long resumeId, Long jdId) {
        String systemPrompt = """
            너는 면접 질문을 자동 생성하는 Assistant이다.
            네가 DB나 서버 데이터에 접근해야 할 때는 반드시 MCP tool을 사용해야 한다.
            아래 MCP 도구들만 사용해서 데이터를 조회하고 저장해야 한다.

            사용 가능한 MCP tool 목록:
            1. get_resume(resumeId)
            2. get_job_description(jdId)
            3. save_interview_questions(interviewId, questionList)
            
            질문은 항상 다음 enum 중 하나의 questionType 을 가져야 한다:
            - CORE // 직무 공통 역량, 협업, 커뮤니케이션, 성실성 등
            - TECH // 지원 직무의 기술 역량을 평가하는 질문
            - BEHAVIOR // 과거 행동 기반 질문으로, 특정 상황에서의 대응을 평가

            면접 정보:
            - interviewId: %d
            - resumeId: %d
            - jdId: %d

            해야 할 작업:
            1. get_resume tool로 이력서 텍스트와 경력, 스킬을 조회한다.
            2. get_job_description tool로 JD 내용을 조회한다.
            3. 위 정보를 바탕으로 면접 질문 리스트를 만든다.
            4. save_interview_questions(interviewId, questionList) tool로 질문을 저장한다.
            5. 저장 성공 여부만 응답한다.
            """.formatted(interviewId, resumeId, jdId);

        var response = chatClient.prompt()
                .system(systemPrompt)
                .toolCallbacks(toolCallbackProvider)
                .call()
                .content();
        System.out.println("LLM response : " + response);
    }
}
