
# Лаборатори №12
## Загварт суурилсан тест ба мини Model Checker

**Хичээл:** Программ хангамжийн чанарын баталгаа ба тест

**Овог нэр:** Ж.Буянхишиг

**Оюутны код:** B232270114

## Ажлын орчин

### Java

```text
openjdk version "17.0.21.1" 2026-11-17
OpenJDK Runtime Environment Temurin-17.0.21.1+2 (build 17.0.21.1+2)
OpenJDK 64-Bit Server VM Temurin-17.0.21.1+2 (build 17.0.21.1+2, mixed mode, sharing)
```

### Maven

```text
Apache Maven 3.10.2 (61b8bc355f4c4325463c22aa9afe4e7811a290f8)
Maven home: D:\user\Downloads\maven\maven
Java version: 17.0.21.1, vendor: Eclipse Adoptium, runtime: C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot
Default locale: en_US, platform encoding: Cp1252, time zone: Asia/Ulaanbaatar
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## Хэсэг A. FSM диаграмм

Бохь зарагч машин нь IDLE, READY, SOLD_OUT гэсэн гурван төлөвтэй.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / ignore (false)
    IDLE --> IDLE : turnCrank / ignore (false)
    IDLE --> IDLE : refill(n) [n > 0] / add gumballs (true)

    READY --> READY : insertCoin / return extra coin (false)
    READY --> IDLE : ejectCoin / hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / dispense, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / dispense, hasCoin=false (true)
    READY --> READY : refill(n) [n > 0] / add gumballs (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / return coin (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / ignore (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / ignore (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / add gumballs (true)
```

### Төлөвүүд

| Төлөв | Тайлбар |
|---|---|
| IDLE | Зоос хүлээж байгаа төлөв |
| READY | Зоос хүлээн авсан төлөв |
| SOLD_OUT | Бохь дууссан төлөв |

### Үйлдлүүд

| Үйлдэл | Тайлбар |
|---|---|
| insertCoin() | Зоос хийх |
| ejectCoin() | Зоос буцааж авах |
| turnCrank() | Бариул эргүүлж бохь авах |
| refill(n) | Бохь нэмж дүүргэх |

### Инвариантууд

- I1: gumballs >= 0
- I2: state == SOLD_OUT <=> gumballs == 0
- I3: hasCoin == true <=> state == READY

Нийт 13 үндсэн шилжилт, 2 эхлэлийн шилжилттэй.

refill(n <= 0) үед false буцааж, төлөв болон бохьны тоог өөрчлөхгүй.
