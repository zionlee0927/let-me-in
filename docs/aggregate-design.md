# Aggregate 설계 과정

## 1. 유스케이스 식별

게임의 핵심 흐름을 먼저 정리했다.

1. 게임을 시작한다 (장면 묘사)
2. 방문자가 도착한다 (도착 행동 수행)
3. 플레이어가 도착 행동을 목격한다
4. 방문자가 문을 두드린다
5. 플레이어가 문틈으로 관찰한다
6. 플레이어가 질문한다
7. 방문자가 응답한다 (감정 상태 변화)
8. 플레이어가 시험한다
9. 방문자가 시험에 반응한다 (감정 상태 변화)
10. 턴 경과 → 인내심 감소
11. 인내심 바닥 → 방문자가 떠남
12. 플레이어가 최종 결정한다
13. 정체 공개, 결과 산출

감정 상태가 게임의 핵심 메커니즘 — 단순 타이머가 아니라 플레이어의 행동에 따라 동적으로 변하는 리소스.

## 2. 명사 추출

유스케이스에서 핵심 명사를 추출했다.

- 게임(Game)
- 방문자(Visitor)
- 대화(Conversation)
- 장면(Scene)
- 결정(Decision)
- 결과(Result)
- 정체(Identity)
- 위장(Disguise)
- 감정 상태(EmotionalState)
- 대사(Dialogue)
- 문(Door)
- 턴(Turn)
- 플레이어(Resident)
- 관찰
- 시험

## 3. 불변식 식별

각 명사가 지켜야 할 규칙(불변식)을 찾았다.

### Aggregate 후보

| 후보 | 불변식 |
|------|--------|
| Game | 게임이 ONGOING일 때만 행동 가능. 결정은 최소 1턴 대화 후에만 가능. |
| Visitor | 인내심 0 이하 시 반드시 떠남. 감정 변화는 성격에 따라 범위 제한. |
| Conversation | 대화는 시간순 보장. 같은 게임에 하나의 대화만 존재. |

### VO로 분류

| 후보 | 이유 |
|------|------|
| Scene | 불변식 없음 → VO |
| Decision | 불변식 없음 → VO (enum) |
| Result | 불변식 없음 → VO (enum) |
| Identity | 불변식 없음 → VO (enum) |
| Disguise | 불변식 없음 → VO |
| EmotionalState | 값 범위 제한 있지만 독립적 생명주기 없음 → VO |
| Dialogue | 불변식 없음 → VO |

### 탈락

| 명사 | 판단 | 이유 |
|------|------|------|
| 문(Door) | Game 상태로 흡수 | 독립 불변식 없음. 열림/닫힘은 GameStatus로 표현 가능 |
| 턴 | Game의 속성 | 독립 생명주기 없음 |
| 플레이어(Resident) | Aggregate 불필요 | 상태가 거의 없음. 관찰 기록은 Conversation에, 결정은 Game에 |
| 관찰 | Conversation의 Dialogue로 통합 | "관찰한다"도 하나의 행동 → 대화 로그에 기록 |
| 시험 | 질문의 한 종류 | 별도 개념 불필요 |

## 4. Aggregate 경계 결정

**불변식이 있고 독립적 생명주기가 있는 것**만 Aggregate로 승격했다.

### Game
한 판의 흐름만 관리. 가볍게.

| 구성 | 분류 | 이유 |
|------|------|------|
| GameId | VO | 식별자 |
| GameStatus | VO | ONGOING / DECIDED / VISITOR_LEFT |
| Scene | VO | 장면 묘사 (시간대, 날씨, 전선 상황) |
| Decision | VO | 최종 결정 (OPEN / REFUSE) |
| Result | VO | 결과 |

### Visitor
감정 상태가 Visitor 안에 있어야 하는 이유 — 인내심 검증이 성격/정체와 묶여야 하니까.

| 구성 | 분류 | 이유 |
|------|------|------|
| VisitorId | VO | 식별자 |
| Identity | VO | 진짜 정체 (국군, 인민군...) |
| Disguise | VO | 위장 신분 |
| Personality | VO | 성격, 말투 |
| Backstory | VO | 사연 |
| EmotionalState | VO | 인내심, 경계심, 절박함 |
| ArrivalAction | VO | 도착 시 행동 |

### Conversation

| 구성 | 분류 | 이유 |
|------|------|------|
| ConversationId | VO | 식별자 |
| GameId | VO | 어떤 게임의 대화인지 (ID 참조) |
| Dialogues | VO 리스트 | 발화 기록 |
| Dialogue | VO | speaker + message |

### 최종 구조

```
Game ──(ID 참조)──> VisitorId
Conversation ──(ID 참조)──> GameId
```

3개의 Aggregate. Resident를 뺀 이유: 플레이어의 상태를 별도로 관리할 불변식이 없다. 관찰 목록은 대화 로그의 일부고, 결정은 Game에 속하니까.

## 5. 왜 ID로만 연결하나?

Aggregate 간 직접 참조 대신 **ID로만 연결**했다.

```kotlin
// ❌ 직접 참조 - 경계가 무너짐
class Game(
    val visitor: Visitor,  // Game 저장할 때 Visitor도 저장?
    val conversation: Conversation
)

// ✅ ID 참조 - 경계 유지
class Game(
    val visitorId: String,  // 필요할 때 Repository에서 조회
)
```

이렇게 하면:
- 각 Aggregate를 독립적으로 저장/조회 가능
- 트랜잭션 경계가 명확함
- 나중에 MSA로 분리해도 구조 변경 최소화

## 6. 도메인 서비스 - Aggregate 협력

여러 Aggregate가 협력해야 할 때는 **도메인 서비스**가 조율한다.

```kotlin
// GameJudge - 결과 판정 시 Game과 Visitor 협력
class GameJudge {
    fun judge(game: Game, visitor: Visitor): Result {
        val judgment = visitor.revealIdentity()  // Visitor가 Judgment VO 생성
        return game.resolve(judgment)            // Game이 VO를 받아 처리
    }
}
```

Aggregate가 서로를 직접 참조하지 않고, **VO를 통해 협력**한다.


## 7. Port 위치 결정 - Application vs Domain

### 고민

LLM 연동을 위한 `VisitorMindPort`를 어디에 둘지 고민했다.

**Application에 두면:**
- 일반적인 헥사고날 구조 (외부 연동은 application에서)
- 하지만 프롬프트 작성 로직이 application에 노출됨

**Domain에 두면:**
- Port 인터페이스가 domain에 위치
- 프롬프트에 필요한 도메인 지식(정체, 위장, 성격 등)이 domain 안에서 완결

### 결정 - Domain에 Port를 둔다

```
domain/visitor/
├── aggregate/Visitor.kt
├── vo/VisitorContext.kt    ← 프롬프트에 필요한 컨텍스트
└── port/VisitorMindPort.kt ← 여기에 Port
```

**이유:**
1. **프롬프트 로직은 도메인 지식이다** - "인민군은 이렇게 말하고, 피난민은 저렇게 말한다"는 게임의 핵심 규칙
2. **VisitorContext가 도메인 VO다** - 프롬프트에 들어갈 내용(정체, 감정, 배경스토리)이 전부 도메인 개념
3. **Visitor가 자신의 컨텍스트를 준비한다** - `visitor.prepareContext()`로 프롬프트 재료를 만듦

Infrastructure의 `OllamaVisitorMind`는 이 컨텍스트를 받아서 HTTP 호출만 한다. 도메인 지식은 domain 안에 있다.
