package com.letmein

import com.letmein.application.visitor.AskVisitorUseCase
import com.letmein.application.game.DecideUseCase
import com.letmein.application.game.GetGameSummaryQuery
import com.letmein.application.game.StartGameUseCase
import com.letmein.application.game.GameSummary
import com.letmein.domain.game.vo.Decision
import com.letmein.domain.game.vo.Result
import com.letmein.domain.visitor.port.VisitorMindPort
import com.letmein.infrastructure.*

fun main(args: Array<String>) {
    val engine = args.firstOrNull() ?: "scripted"
    val visitorMind = createVisitorMind(engine)

    println("엔진: $engine")
    println()

    val gameRepo = InMemoryGameRepository()
    val visitorRepo = InMemoryVisitorRepository()
    val conversationRepo = InMemoryConversationRepository()

    val startGameUseCase = StartGameUseCase(gameRepo, visitorRepo, conversationRepo)
    val askVisitorUseCase = AskVisitorUseCase(gameRepo, visitorRepo, conversationRepo, visitorMind)
    val decideUseCase = DecideUseCase(gameRepo, visitorRepo)
    val getGameSummaryQuery = GetGameSummaryQuery(gameRepo, conversationRepo)

    val (gameId, scene, firstAppearance, arrivalAction) = startGameUseCase.execute()

    println("=== 문 열어 ===")
    println()
    println(scene.description)
    println()
    println("${firstAppearance.description} ${arrivalAction.description}")
    println()
    println("명령어: 질문할 내용 입력 / '열어' / '거부' / '종료'")
    println()

    while (true) {
        print("> ")
        val input = readlnOrNull()?.trim() ?: break
        if (input.isEmpty()) continue

        when (input) {
            "열어" -> {
                try {
                    val result = decideUseCase.execute(gameId, Decision.OPEN)
                    println()
                    printResult(result)
                    break
                } catch (e: IllegalStateException) {
                    println("아직 결정할 수 없습니다. 먼저 질문하세요.")
                    println()
                }
            }
            "거부" -> {
                try {
                    val result = decideUseCase.execute(gameId, Decision.REFUSE)
                    println()
                    printResult(result)
                    break
                } catch (e: IllegalStateException) {
                    println("아직 결정할 수 없습니다. 먼저 질문하세요.")
                    println()
                }
            }
            "종료" -> {
                println("게임을 종료합니다.")
                break
            }
            else -> {
                val askResult = askVisitorUseCase.execute(gameId, input)
                if (askResult.departure != null) {
                    // 인내심 바닥 - 마지막 응답 없이 바로 떠남
                    println()
                    println(askResult.departure.description)
                    println(askResult.departure.consequence)
                    break
                }
                println("\n[${askResult.reaction.appearance}]")
                println("[방문자] ${askResult.reaction.message}")
                println()
            }
        }
    }

    printSummary(getGameSummaryQuery.execute(gameId))
}

private fun printResult(result: Result) {
    when (result) {
        Result.SAFE_OPEN -> println("문을 열었습니다. 아군이었습니다. 동포를 구했습니다.")
        Result.DANGEROUS_OPEN -> println("문을 열었습니다. 적군이었습니다... 가족이 위험합니다.")
        Result.GUILTY_REFUSE -> println("문을 열지 않았습니다. 아군이었습니다... 동포를 외면했습니다.")
        Result.SAFE_REFUSE -> println("문을 열지 않았습니다. 적군이었습니다. 위기를 넘겼습니다.")
    }
}

private fun printSummary(summary: GameSummary) {
    println()
    println("=== 게임 요약 ===")
    println("진행 턴: ${summary.turnCount}")
    if (summary.dialogues.isNotEmpty()) {
        println()
        println("[대화 기록]")
        summary.dialogues.forEach { println("  $it") }
    }
}



private fun createVisitorMind(engine: String): VisitorMindPort {
    val model = System.getenv("OLLAMA_MODEL") ?: "qwen2.5:7b"
    return when (engine) {
        "scripted" -> ScriptedVisitorMind()
        "ollama" -> {
            println("모델: $model")
            OllamaVisitorMind(baseUrl = "http://localhost:11434", model = model)
        }
        "api" -> {
            println("api 엔진은 아직 구현되지 않았습니다. scripted로 실행합니다.")
            ScriptedVisitorMind()
        }
        else -> {
            println("알 수 없는 엔진: $engine (scripted, ollama, api 중 선택)")
            println("기본값 scripted로 실행합니다.")
            ScriptedVisitorMind()
        }
    }
}
