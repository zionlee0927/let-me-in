package com.letmein.domain.visitor.vo

data class VisitorContext(
    val identity: Identity,
    val disguise: Disguise,
    val backstory: Backstory,
    val personality: Personality,
    val emotionalState: EmotionalState,
    val sceneDescription: String,
    val dialogueHistory: List<String>,
    val playerMessage: String,
) {
    fun toResponsePrompt(): String {
        val historySection = if (dialogueHistory.isNotEmpty()) {
            "[이전 대화]\n${dialogueHistory.joinToString("\n")}\n\n"
        } else ""
        
        return """
            너는 1951년 한국전쟁 중 강원도 산골 민가 문 밖에 서 있는 방문자다.
            집주인이 문 안에서 너에게 말을 걸고 있다.
            
            [너의 위장 신분] $disguise
            [너의 배경 이야기] ${backstory.value}
            [너의 성격] ${personality.description}
            
            $historySection[집주인이 방금 한 말]
            "${playerMessage}"
            
            [규칙]
            1. 집주인의 질문에 직접 대답하라
            2. 배경 이야기를 바탕으로 구체적으로 답하라
            3. 2문장 이내로 짧게 답하라
            4. 반드시 한국어로만 답하라 (중국어, 영어 금지)
            5. 이모지 사용 금지
            
            반드시 아래 JSON 형식으로 응답하라:
            {"message":"너의 대사","appearance":"3인칭 외형 묘사 (예: 그의 손이 떨린다)","patienceDelta":-1,"alertnessDelta":0,"desperationDelta":0}
        """.trimIndent()
    }

    fun toDeparturePrompt(): String = """
        너는 1951년 한국전쟁 배경의 게임 나레이터다.
        
        방문자는 문 앞에 서 있었지만 문은 끝내 열리지 않았다. 인내심이 바닥났다.
        
        [성격] ${personality.description}
        [인내심] ${emotionalState.patience}/10
        
        방문자가 떠나는 모습을 묘사하라.
        
        아래 JSON 형식으로만 응답하라:
        {"description":"떠나는 행동 (1~2문장)","consequence":"이후 결과 (1문장)"}
        
        주의: 반드시 한국어로만 응답하라. 중국어, 영어, 다른 언어 절대 금지.
    """.trimIndent()
}
