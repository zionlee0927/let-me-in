package com.letmein.infrastructure

import com.letmein.domain.visitor.port.VisitorMindPort
import com.letmein.domain.visitor.vo.DepartureResult
import com.letmein.domain.visitor.vo.VisitorContext
import com.letmein.domain.visitor.vo.VisitorReaction

class ScriptedVisitorMind : VisitorMindPort {

    private val responses = listOf(
        "제발요... 하룻밤만 재워주세요.",
        "밖이 너무 추워요. 얼어 죽을 것 같습니다.",
        "저는 그냥 피난민입니다. 의심하지 마세요.",
        "가족이 어디 있는지도 모릅니다...",
        "며칠째 굶었어요. 물이라도 한 모금...",
        "인민군이 아닙니다. 정말이에요.",
        "고향이 불타서 갈 곳이 없어요.",
        "날이 밝으면 바로 떠나겠습니다.",
        "제 눈을 보세요. 거짓말이 아닙니다.",
        "살려주세요... 제발...",
    )

    private val appearances = listOf(
        "눈빛이 불안하게 흔들린다",
        "이마에 식은땀이 맺혀 있다",
        "입술을 떨고 있다",
        "손을 꼭 쥐고 있다",
        "고개를 숙인 채 눈을 피한다",
    )

    private var responseIndex = 0

    override fun respond(context: VisitorContext): VisitorReaction {
        val message = responses[responseIndex % responses.size]
        val appearance = appearances[responseIndex % appearances.size]
        responseIndex++
        return VisitorReaction(
            message = message,
            appearance = appearance,
            patienceDelta = -1,
            alertnessDelta = 0,
            desperationDelta = 1,
        )
    }

    override fun generateDepartureAction(context: VisitorContext): DepartureResult {
        return DepartureResult(
            description = "방문자가 고개를 떨구고 어둠 속으로 사라진다.",
            consequence = "그 후 어떻게 되었는지 알 수 없다.",
        )
    }
}
