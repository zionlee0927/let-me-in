# 문 열어 (Let Me In)

6.25 전쟁 배경의 심리 설득 시뮬레이션 게임. 강원도 산골 민가의 주인이 되어, 문 밖의 방문자가 누구인지 판단하고 문을 열어줄지 결정한다.

> 자세한 기획은 [docs/concept.md](docs/concept.md) 참고

---

## 게임 컨셉

- **배경:** 1951년 강원도 산골. 전선이 수시로 바뀌는 마을.
- **플레이어:** 민가 주인. 가족을 지켜야 한다.
- **방문자:** LLM이 조종. 국군 탈출병, 인민군 위장, 피난민, 중공군 낙오병, 빨치산 등.
- **핵심:** 관찰하고, 질문하고, 판단해서 문을 열지 말지 결정. 열어줬는데 적이면 위험, 안 열어줬는데 아군이면 죄책감.

---

## 기술 스택

- Kotlin 2.1.20 (순수, 프레임워크 없음)
- Gradle 8.14
- JVM 21 (Amazon Corretto)
- LLM: Ollama (로컬)
- 테스트: JUnit 5 + ArchUnit

---

## 아키텍처

DDD + 헥사고날 아키텍처.

```
┌─────────────────────────────────────────────────────────┐
│                    Infrastructure                        │
│  (Ollama 연동, InMemory 저장소, CLI)                      │
└────────────────────────┬────────────────────────────────┘
                         │ 구현
┌────────────────────────▼────────────────────────────────┐
│                     Application                          │
│  (UseCase가 여러 Aggregate를 조율)                        │
└────────────────────────┬────────────────────────────────┘
                         │ 의존
┌────────────────────────▼────────────────────────────────┐
│                       Domain                             │
│  ┌─────────┐    ┌─────────┐    ┌──────────────┐         │
│  │  Game   │◄──►│ Visitor │◄──►│ Conversation │         │
│  └─────────┘ ID └─────────┘ ID └──────────────┘         │
│                      │                                   │
│                      │ Port (interface)                  │
│                      ▼                                   │
│               VisitorMindPort ──────► LLM (외부)         │
└─────────────────────────────────────────────────────────┘
```

### 설계 철학

**Aggregate 경계**
- Aggregate 간 직접 참조 금지. ID로만 연결해서 경계를 명확히 한다.
- 같은 바운디드 컨텍스트 내에서 Application 서비스가 여러 Repository를 통해 Aggregate들을 조율한다.
- 불변식이 없으면 Aggregate로 만들지 않는다.

**Port와 Adapter**
- Domain은 외부 의존성 없이 순수하게 유지. 외부 연동은 Port(인터페이스)로 추상화한다.
- Outbound Adapter가 ACL(Anti-Corruption Layer) 역할. 외부 시스템의 모델을 도메인 모델로 번역해서 도메인 오염을 방지한다.

**도메인 서비스**
- 여러 Aggregate가 협력해야 하는 로직은 도메인 서비스가 조율한다.
- 도메인 서비스도 Port를 통해 외부와 소통. 직접 인프라 의존 금지.

아키텍처 제약은 [ArchUnit 테스트](src/test/kotlin/com/letmein/architecture/)로 강제.

---

## Aggregate 설계

유스케이스에서 명사를 추출하고, 불변식을 찾아 Aggregate 경계를 정했다.

| Aggregate | 불변식 |
|-----------|--------|
| **Game** | 종료된 게임에서는 행동 불가. 결정은 최소 1턴 대화 후에만 가능. |
| **Visitor** | 인내심 0 이하 시 반드시 떠남. 감정 변화는 성격에 따라 범위 제한. |
| **Conversation** | 대화는 시간순 보장. |

불변식이 다르면 트랜잭션 경계가 다르다. 그래서 분리하고 ID로만 연결했다.

> 자세한 설계 과정은 [docs/aggregate-design.md](docs/aggregate-design.md) 참고

---

## 패키지 구조

```
com.letmein/
├── domain/           # 비즈니스 로직 (순수 Kotlin, 외부 의존성 없음)
│   └── {도메인}/
│       ├── aggregate/    # Aggregate Root
│       ├── vo/           # Value Object
│       ├── service/      # 도메인 서비스 (Aggregate 협력 조율)
│       ├── port/         # 외부 연동 인터페이스 (Outbound Port)
│       └── repository/   # 저장소 인터페이스
├── application/      # 유스케이스 (여러 Aggregate 조율, 트랜잭션 경계)
│   └── {기능}/           # UseCase, Query, Result
└── infrastructure/   # Port/Repository 구현체 (Adapter)
    └── (ACL 역할 - 외부 모델 → 도메인 모델 번역)
```

---

## 실행 방법

### 빌드
```bash
./gradlew build
```

### 게임 실행

```bash
# scripted (기본값) - LLM 없이 미리 정의된 응답
./gradlew run

# ollama - 로컬 Ollama 사용
./gradlew run --args="ollama"
```

### Ollama 설정

```bash
# Ollama 설치 후 모델 다운로드
ollama pull qwen2.5:7b

# 또는 Docker로 실행
docker run -d -p 11434:11434 ollama/ollama
docker exec -it <container_id> ollama pull qwen2.5:7b

# 다른 모델 사용 시
OLLAMA_MODEL=llama3:8b ./gradlew run --args="ollama"
```

### 테스트
```bash
./gradlew test
```

---

## 개발 가이드라인

### DDD 원칙
- Aggregate 간 직접 참조 금지, ID로만 연결
- 불변식이 없으면 Aggregate로 만들지 않는다
- 도메인 서비스는 Port를 통해 외부와 소통

### 아키텍처 원칙
- domain은 외부 의존성 없음 (순수 Kotlin)
- 의존성 방향: infrastructure → application → domain
- Port는 반드시 인터페이스

### 개발 프로세스
- Red → Implement (테스트 먼저, 구현)
- 아키텍처 제약은 ArchUnit으로 강제
- 필요할 때 설계 변경 (과도한 사전 설계 지양)

### 패키지 규칙
- aggregate/, vo/, event/, port/, service/ 하위 패키지 구조
- VO는 Entity/Aggregate/Service 참조 금지
- Event는 Entity/Aggregate/Service/Repository 참조 금지

---
