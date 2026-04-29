package com.letmein.domain.game.service

import com.letmein.domain.game.vo.GameScenario
import com.letmein.domain.game.vo.Scene
import com.letmein.domain.visitor.vo.*

open class ScenarioFactory {

    open fun generate(): GameScenario {
        val identity = Identity.entries.random()
        val disguise = pickDisguise(identity)
        val profile = pickProfile(disguise)
        val scene = pickScene()
        val emotionalState = EmotionalState(
            patience = (5..8).random(),
            alertness = (3..7).random(),
            desperation = (3..7).random(),
        )

        val finalAppearance = applyHint(profile.firstAppearance, identity)

        return GameScenario(
            scene = scene,
            identity = identity,
            disguise = disguise,
            personality = profile.personality,
            emotionalState = emotionalState,
            firstAppearance = finalAppearance,
            arrivalAction = profile.arrivalAction,
            backstory = profile.backstory,
        )
    }

    private fun applyHint(base: FirstAppearance, identity: Identity): FirstAppearance {
        val isEnemy = identity in listOf(
            Identity.NORTH_KOREAN_DISGUISED,
            Identity.CHINESE_STRAGGLER,
            Identity.PARTISAN
        )
        
        val roll = (1..100).random()
        
        val hint = when {
            isEnemy && roll <= 30 -> suspiciousHints.random()
            !isEnemy && roll <= 20 -> suspiciousHints.random() // 아군도 수상해 보일 수 있음
            else -> null
        }
        
        return if (hint != null) {
            FirstAppearance("${base.description} $hint")
        } else {
            base
        }
    }

    private val suspiciousHints = listOf(
        "군복이 몸에 맞지 않는다.",
        "계급장이 어딘가 어색하다.",
        "눈빛이 불안하게 흔들린다.",
        "말투가 어딘가 어색하다.",
        "손이 미세하게 떨린다.",
        "두리번거리며 경계한다.",
        "땀이 비 오듯 흐른다.",
    )

    private fun pickDisguise(identity: Identity): Disguise = when (identity) {
        Identity.REFUGEE, Identity.SOUTH_KOREAN_SOLDIER ->
            listOf(
                Disguise.REFUGEE, Disguise.WOUNDED_SOLDIER, Disguise.CIVILIAN,
                Disguise.SOUTH_KOREAN_SOLDIER, Disguise.OFFICER, Disguise.MEDIC
            ).random()
        else ->
            listOf(
                Disguise.REFUGEE, Disguise.SOUTH_KOREAN_SOLDIER, Disguise.CIVILIAN,
                Disguise.WOUNDED_SOLDIER, Disguise.OFFICER, Disguise.MILITARY_POLICE, Disguise.MEDIC
            ).random()
    }

    private fun pickScene(): Scene {
        val time = listOf("깊은 밤", "새벽녘", "해질 무렵", "한밤중", "동틀 무렵").random()
        val weather = listOf(
            "비가 내리고", "눈이 흩날리고", "안개가 자욱하고", 
            "바람이 거세게 불고", "이슬비가 내리고", "찬바람이 불고",
        ).random()
        val warStatus = listOf(
            "멀리서 포성이 들린다",
            "전선이 가까워 긴장감이 감돈다",
            "며칠째 총소리가 끊이지 않는다",
            "마을이 고요하지만 불안하다",
            "어젯밤 근처에서 교전이 있었다",
            "낮에 비행기가 지나갔다",
            "산 너머에서 연기가 피어오른다",
        ).random()
        return Scene("$time, $weather $warStatus.")
    }

    private data class VisitorProfile(
        val firstAppearance: FirstAppearance,
        val personality: Personality,
        val arrivalAction: ArrivalAction,
        val backstory: Backstory,
    )

    private fun pickProfile(disguise: Disguise): VisitorProfile = when (disguise) {
        Disguise.REFUGEE -> listOf(
            VisitorProfile(
                FirstAppearance("누더기를 걸친 사내가"),
                Personality("겁에 질려 있고 말을 더듬는다"),
                ArrivalAction("지친 몸을 이끌고 마당에 들어서며 문을 두드린다"),
                Backstory("화천 쪽에서 인민군이 들이닥쳐 가족과 헤어졌다. 며칠째 굶으며 산길을 헤맸다."),
            ),
            VisitorProfile(
                FirstAppearance("때 묻은 옷을 입은 중년 남자가"),
                Personality("조용하고 체념한 듯하다"),
                ArrivalAction("두리번거리며 조심스럽게 다가와 문 앞에 선다"),
                Backstory("철원에서 피난 나왔다. 아내와 어린 자식이 어디 있는지 모른다."),
            ),
            VisitorProfile(
                FirstAppearance("헐벗은 차림의 젊은이가"),
                Personality("급하고 다급하게 말한다"),
                ArrivalAction("헐떡이며 마당으로 뛰어들어 문을 두드린다"),
                Backstory("양구 마을이 불탔다. 혼자 살아남아 남쪽으로 내려가는 중이다."),
            ),
            VisitorProfile(
                FirstAppearance("초라한 행색의 노인이"),
                Personality("눈치를 많이 보며 소심하다"),
                ArrivalAction("울타리 밖에서 한참을 서성이다 조심스럽게 문을 두드린다"),
                Backstory("인제에서 왔다. 마을 사람들이 모두 떠나 혼자 남았다가 뒤늦게 피난길에 올랐다."),
            ),
            VisitorProfile(
                FirstAppearance("맨발의 여인이"),
                Personality("지쳐서 말수가 적다"),
                ArrivalAction("비틀거리며 마당에 들어서더니 문 앞에 주저앉는다"),
                Backstory("평강에서부터 걸어왔다. 신발이 닳아 맨발이다. 어디로 가야 할지 모르겠다."),
            ),
        ).random()

        Disguise.WOUNDED_SOLDIER -> listOf(
            VisitorProfile(
                FirstAppearance("피투성이 군복 차림의 사내가"),
                Personality("고통스러워하며 말이 끊긴다"),
                ArrivalAction("피를 흘리며 비틀거리다 문 앞에 쓰러진다"),
                Backstory("며칠 전 전투에서 부상당했다. 부대와 떨어져 혼자 내려오는 중이다."),
            ),
            VisitorProfile(
                FirstAppearance("한쪽 팔을 붙잡은 군인이"),
                Personality("이를 악물고 버티는 듯하다"),
                ArrivalAction("고통스럽게 문을 두드린다"),
                Backstory("매복 공격을 받아 동료들을 잃었다. 총상을 입고 겨우 여기까지 왔다."),
            ),
            VisitorProfile(
                FirstAppearance("다리를 절뚝이는 군인이"),
                Personality("힘겹게 말하지만 또렷하다"),
                ArrivalAction("절뚝거리며 다가와 문에 기댄다"),
                Backstory("후퇴 중 낙오되었다. 다리를 다쳐 제대로 걷지 못한다."),
            ),
            VisitorProfile(
                FirstAppearance("얼굴이 창백한 군인이"),
                Personality("열이 있는 듯 말이 어눌하다"),
                ArrivalAction("담벼락을 짚으며 간신히 문 앞까지 온다"),
                Backstory("파편에 맞아 옆구리를 다쳤다. 상처가 곪아 열이 난다."),
            ),
            VisitorProfile(
                FirstAppearance("찢어진 군복의 사내가"),
                Personality("정신이 오락가락하는 듯하다"),
                ArrivalAction("중얼거리며 마당을 헤매다 문을 발견하고 다가온다"),
                Backstory("포격에 휩쓸려 동료들이 죽었다. 며칠째 제대로 먹지도 자지도 못했다."),
            ),
        ).random()

        Disguise.SOUTH_KOREAN_SOLDIER -> listOf(
            VisitorProfile(
                FirstAppearance("국군 군복 차림의 젊은 병사가"),
                Personality("군인답게 간결하고 단호하다"),
                ArrivalAction("주위를 경계하며 빠르게 다가와 문을 두드린다"),
                Backstory("정찰 임무 중 부대와 연락이 끊겼다. 아군 지역으로 돌아가는 중이다."),
            ),
            VisitorProfile(
                FirstAppearance("군복을 단정히 입은 병사가"),
                Personality("예의 바르고 정중하다"),
                ArrivalAction("정중하게 문 앞에 선다"),
                Backstory("전령으로 이동 중이다. 날이 저물어 하룻밤 묵어가려 한다."),
            ),
            VisitorProfile(
                FirstAppearance("지친 기색의 군인이"),
                Personality("지쳐 있지만 절도가 있다"),
                ArrivalAction("숨을 고르며 조심스럽게 문을 두드린다"),
                Backstory("후퇴 명령을 받고 이동 중이다. 체력이 바닥나 쉬어가야 한다."),
            ),
            VisitorProfile(
                FirstAppearance("총을 든 군인이"),
                Personality("경계심이 강하고 날카롭다"),
                ArrivalAction("주변을 살피며 문 앞에 선다"),
                Backstory("적 후방에서 탈출해 왔다. 추격당하고 있을지 모른다."),
            ),
            VisitorProfile(
                FirstAppearance("군모를 벗어 든 병사가"),
                Personality("침착하지만 긴장한 기색이 있다"),
                ArrivalAction("문을 두드린다"),
                Backstory("소대가 전멸했다. 유일한 생존자로 본대에 보고하러 가는 중이다."),
            ),
        ).random()

        Disguise.CIVILIAN -> listOf(
            VisitorProfile(
                FirstAppearance("평범한 차림의 농부가"),
                Personality("소박하고 순박한 말투다"),
                ArrivalAction("마당에 들어서며 인기척을 낸다"),
                Backstory("이웃 마을에서 왔다. 식량을 구하러 다니다 날이 저물었다."),
            ),
            VisitorProfile(
                FirstAppearance("낡은 두루마기를 입은 사내가"),
                Personality("말이 많고 수다스럽다"),
                ArrivalAction("조심스럽게 울타리를 넘어 문 앞에 선다"),
                Backstory("산 너머 마을 사람이다. 친척을 찾아가는 길에 길을 잃었다."),
            ),
            VisitorProfile(
                FirstAppearance("보따리를 멘 장사꾼이"),
                Personality("영악하고 눈치가 빠르다"),
                ArrivalAction("두리번거리다 문을 조용히 두드린다"),
                Backstory("장사하러 다니는 보부상이다. 하룻밤 묵어갈 곳을 찾고 있다."),
            ),
            VisitorProfile(
                FirstAppearance("지게를 진 나무꾼이"),
                Personality("과묵하고 말이 없다"),
                ArrivalAction("묵묵히 마당으로 들어와 문 앞에 선다"),
                Backstory("나무꾼이다. 산에서 내려오다 날이 저물어 길을 잃었다."),
            ),
            VisitorProfile(
                FirstAppearance("약상자를 든 사내가"),
                Personality("겸손하고 조심스럽다"),
                ArrivalAction("허리를 숙이며 문 앞에서 기다린다"),
                Backstory("떠돌이 약장수다. 전쟁통에 장사가 안 돼 끼니를 거르고 있다."),
            ),
            VisitorProfile(
                FirstAppearance("투박한 차림의 농부가"),
                Personality("투박하지만 진솔하다"),
                ArrivalAction("큰 소리로 인기척을 내며 마당에 들어선다"),
                Backstory("옆 골짜기 농부다. 소를 찾다가 여기까지 왔다."),
            ),
        ).random()

        Disguise.OFFICER -> listOf(
            VisitorProfile(
                FirstAppearance("장교 계급장을 단 군인이"),
                Personality("권위적이지만 지쳐 보인다"),
                ArrivalAction("당당하게 문 앞에 서서 문을 두드린다"),
                Backstory("중위다. 부대가 궤멸되어 후방으로 이동 중이다. 병사들을 모두 잃었다."),
            ),
            VisitorProfile(
                FirstAppearance("더러워진 장교복의 사내가"),
                Personality("침착하지만 초조함이 묻어난다"),
                ArrivalAction("주위를 살피며 문을 두드린다"),
                Backstory("소위로 임관한 지 얼마 안 됐다. 첫 전투에서 부대가 흩어졌다."),
            ),
            VisitorProfile(
                FirstAppearance("권총집을 찬 장교가"),
                Personality("명령조로 말하지만 목소리가 떨린다"),
                ArrivalAction("급하게 문을 두드린다"),
                Backstory("대위다. 작전 실패 후 책임을 지고 본부로 복귀하는 중이다."),
            ),
            VisitorProfile(
                FirstAppearance("군복에 피가 묻은 장교가"),
                Personality("냉정하지만 눈에 슬픔이 서려 있다"),
                ArrivalAction("천천히 문 앞에 다가선다"),
                Backstory("중대장이었다. 부하들이 눈앞에서 죽었다. 혼자 살아남았다."),
            ),
        ).random()

        Disguise.MILITARY_POLICE -> listOf(
            VisitorProfile(
                FirstAppearance("헌병 완장을 찬 군인이"),
                Personality("딱딱하고 사무적이다"),
                ArrivalAction("문을 세게 두드린다"),
                Backstory("탈영병을 추적 중이다. 이 근처에서 수상한 자를 봤는지 물어보러 왔다."),
            ),
            VisitorProfile(
                FirstAppearance("헌병 복장의 젊은 병사가"),
                Personality("긴장한 듯 목소리가 높다"),
                ArrivalAction("손전등을 비추며 문 앞에 선다"),
                Backstory("간첩 색출 작전 중이다. 마을 주민들에게 협조를 구하고 있다."),
            ),
            VisitorProfile(
                FirstAppearance("완장을 찬 덩치 큰 군인이"),
                Personality("위압적이지만 피곤해 보인다"),
                ArrivalAction("문을 쾅쾅 두드린다"),
                Backstory("후방 교란 공작원을 쫓고 있다. 수상한 사람을 봤는지 확인하러 왔다."),
            ),
        ).random()

        Disguise.MEDIC -> listOf(
            VisitorProfile(
                FirstAppearance("십자 완장을 찬 위생병이"),
                Personality("차분하고 침착하다"),
                ArrivalAction("조심스럽게 문을 두드린다"),
                Backstory("야전병원에서 근무했다. 병원이 폭격당해 후방으로 이동 중이다."),
            ),
            VisitorProfile(
                FirstAppearance("피 묻은 가운을 입은 사내가"),
                Personality("지쳐 있지만 눈빛은 또렷하다"),
                ArrivalAction("문에 기대며 노크한다"),
                Backstory("군의관이다. 부상병들을 치료하다 부대와 떨어졌다."),
            ),
            VisitorProfile(
                FirstAppearance("구급낭을 멘 젊은 병사가"),
                Personality("순박하고 말이 어눌하다"),
                ArrivalAction("두리번거리다 문을 발견하고 다가온다"),
                Backstory("위생병으로 징집됐다. 의료 물자를 나르다 길을 잃었다."),
            ),
            VisitorProfile(
                FirstAppearance("붕대를 감은 손의 위생병이"),
                Personality("담담하게 말한다"),
                ArrivalAction("천천히 문 앞에 선다"),
                Backstory("부상병을 후송하다 본인도 다쳤다. 치료받을 곳을 찾고 있다."),
            ),
        ).random()
    }
}
