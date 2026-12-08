
# Лаборатори №12
## Загварт суурилсан тест ба мини Model Checker

**Хичээлийн нэр:** Программ хангамжийн чанарын баталгаа ба тест

**Оюутны нэр:** Ж.Буянхишиг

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

## Хэсэг B. Шилжилтийн 100% хамралттай тест

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| 1 | Эхлэл | new | n > 0 | IDLE | initialIdle |
| 2 | Эхлэл | new | n == 0 | SOLD_OUT | initialSoldOut |
| 3 | IDLE | insertCoin | - | READY | idleInsertCoin |
| 4 | IDLE | ejectCoin | - | IDLE | idleEjectCoin |
| 5 | IDLE | turnCrank | - | IDLE | idleTurnCrank |
| 6 | IDLE | refill | n > 0 | IDLE | idleRefill |
| 7 | READY | insertCoin | - | READY | readyInsertCoin |
| 8 | READY | ejectCoin | - | IDLE | readyEjectCoin |
| 9 | READY | turnCrank | gumballs > 1 | IDLE | readyTurnCrankToIdle |
| 10 | READY | turnCrank | gumballs == 1 | SOLD_OUT | readyTurnCrankToSoldOut |
| 11 | READY | refill | n > 0 | READY | readyRefill |
| 12 | SOLD_OUT | insertCoin | - | SOLD_OUT | soldOutInsertCoin |
| 13 | SOLD_OUT | ejectCoin | - | SOLD_OUT | soldOutEjectCoin |
| 14 | SOLD_OUT | turnCrank | - | SOLD_OUT | soldOutTurnCrank |
| 15 | SOLD_OUT | refill | n > 0 | IDLE | soldOutRefill |
| 16 | Дурын төлөв | refill | n <= 0 | Өөрчлөлтгүй | invalidRefill |

13 үндсэн шилжилт болон 2 эхлэлийн шилжилт бүрд тусдаа тест бичсэн.
Мөн буруу утгатай refill үйлдлийг шалгах нэмэлт тест бичсэн.

Шилжилтийн хамралт: 13/13 = 100%.


### Тестийн үр дүн

Тест ажиллуулсан команд:

`mvn clean test`

```text
Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: 26.902 s
```

- Нийт тест: 16
- Амжилттай тест: 16
- Амжилтгүй тест: 0
- Шилжилтийн хамралт: 100%

Тестийн бүтэн гаралт: [mvn-test-B.txt](results/mvn-test-B.txt)

### Юуг баталсан, юуг баталж чадаагүй вэ?

Шилжилтийн тестүүд нь төлөвийн машины бүх үндсэн
шилжилт сонгосон тестийн нөхцөлд зөв ажиллаж байгааг
баталсан. Гэвч бүх боломжит үйлдлийн дараалалд
инвариантууд үргэлж биелж байгааг баталж чадахгүй.
Бүх тест амжилттай болсон ч системд нуугдмал
алдаа байх боломжтой.


## Хэсэг C. Mini Bounded Model Checker

ExplorerTest.java файлд JUnit ашиглан гүн 0-5 хүртэлх
бүх боломжит үйлдлийн дарааллыг шалгах checker бичсэн.

### Шалгалтын нөхцөл

- Үйлдлүүд: insertCoin, ejectCoin, turnCrank, refill(2)
- Эхний бохьны тоо: 0, 1, 3
- Хайлтын гүн: 0-5
- Хайлтын арга: Iterative deepening

### Дарааллын тоо

| Гүн | Дарааллын тоо |
|---|---:|
| 0 | 3 |
| 1 | 12 |
| 2 | 48 |
| 3 | 192 |
| 4 | 768 |
| 5 | 3072 |
| Нийт | 4095 |

### Checker-ийн үр дүн

```text
Checked: 4095
Violations: 196
First counterexample: Initial=1, Sequence=[insertCoin, turnCrank], Broken=[I3], State=SOLD_OUT, Gumballs=0, HasCoin=true

Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
BUILD FAILURE
Total time: 8.791 s
```

- Нийт шалгасан дараалал: 4095
- Зөрчилтэй дараалал: 196
- Зөрчилгүй дараалал: 3899
- Зөрчлийн хувь: 4.79%

Бүтэн гаралт: [checker-bug.txt](results/checker-bug.txt)

### Хамгийн богино сөрөг жишээ

Эхний бохьны тоо: 1

Үйлдлийн дараалал:

1. insertCoin()
2. turnCrank()

| Үйлдэл | Төлөв | Gumballs | hasCoin |
|---|---|---:|---|
| new GumballMachine(1) | IDLE | 1 | false |
| insertCoin() | READY | 1 | true |
| turnCrank() | SOLD_OUT | 0 | true |

Сүүлийн бохийг авсны дараа hasCoin талбар true хэвээр
үлдсэн тул I3 инвариант зөрчигдсөн.

### Хэсэг B-ийн тест яагаад алдааг илрүүлээгүй вэ?

Хэсэг B-ийн readyTurnCrankToSoldOut тест нь машины
төлөв, үлдсэн бохьны тоо, гаргасан бохьны тоог шалгасан
боловч hasCoin талбарыг шалгаагүй.

Иймээс бүх 16 тест амжилттай ажилласан ч I3 инвариантын
зөрчил илрээгүй. Model checker нь бүх дарааллын төгсгөлд
инвариантуудыг шалгаснаар уг алдааг илрүүлсэн.

Хайлтын гүнийг 0-ээс 5 хүртэл өсгөж шалгасан тул
олдсон эхний сөрөг жишээ хамгийн богино байна.


## Хэсэг D. Алдааг засах ба дахин баталгаажуулах

### D1. Регресс тест

Model checker-ийн илрүүлсэн хамгийн богино сөрөг
жишээнд үндэслэн regressionLastGumball нэртэй
JUnit тест нэмсэн.

Тест нь нэг бохьтой машинд зоос хийж, сүүлийн
бохийг авсны дараа hasCoin талбар false болсон
эсэхийг шалгана.

Засварын өмнөх үр дүн:

```text
Tests run: 17, Failures: 1, Errors: 0, Skipped: 0
BUILD FAILURE
Total time: 3.978 s
```

Нийт 17 тестээс 16 тест амжилттай, 1 тест
амжилтгүй ажилласан.

Бүтэн гаралт:
[mvn-test-regression-red.txt](results/mvn-test-regression-red.txt)


### D2. Алдааг засах

GumballMachine.java файлын turnCrank() методод
сүүлийн бохийг авсны дараа hasCoin талбар true
хэвээр үлдэж байсан алдааг зассан.

SOLD_OUT төлөвт шилжих үед hasCoin = false;
гэсэн нэг мөр код нэмсэн.

### Засварын diff

```diff
         if (gumballs > 0) {
             hasCoin = false;
             state = State.IDLE;
         } else {
+            hasCoin = false;
             state = State.SOLD_OUT;
         }
```

### Засварын дараах Model Checker-ийн үр дүн

```text
Checked: 4095
Violations: 0
First counterexample: null
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Бүтэн гаралт:
[checker-clean.txt](results/checker-clean.txt)

### Эцсийн тестийн үр дүн

```text
Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: 7.224 s
```

Бүтэн гаралт:
[mvn-test-final.txt](results/mvn-test-final.txt)

### Засварын өмнөх болон дараах үр дүн

| Үзүүлэлт | Засварын өмнө | Засварын дараа |
|---|---:|---:|
| Шалгасан дараалал | 4095 | 4095 |
| Зөрчилтэй дараалал | 196 | 0 |
| Зөрчилгүй дараалал | 3899 | 4095 |
| Регресс тест | FAIL | PASS |
| Model Checker | FAIL | PASS |

Засварын дараа бүх 18 тест амжилттай ажиллаж,
I1, I2, I3 инвариантууд шалгасан бүх дараалалд
биелсэн.

### Гүн 5 хүртэл зөрчилгүй гэдэг нь бүрэн баталгаа мөн үү?

Гүн 5 хүртэл зөрчилгүй байгаа нь зөвхөн сонгосон
эхний утгууд болон үйлдлүүдийн хүрээнд инвариантууд
биелж байгааг баталж байна. Гэхдээ 5-аас олон
үйлдэлтэй дараалал болон шалгаагүй бусад утгуудад
алдаа байхгүй гэсэн бүрэн баталгаа биш юм.

## Дүгнэлт

Энэхүү лабораторийн ажлаар загварт суурилсан тест
болон инвариант шалгалтын ялгааг практикт судалсан.
Mermaid ашиглан бохь зарагч машины гурван төлөв,
13 үндсэн шилжилт, хоёр эхлэлийн шилжилтийг
загварчилсан.
Загварт суурилсан 16 тест амжилттай ажилласан боловч
нуугдмал алдааг илрүүлж чадаагүй.
Model Checker ашиглан 4095 дарааллыг шалгахад
196 дараалалд I3 инвариантын зөрчил илэрсэн.
Хамгийн богино сөрөг жишээнд үндэслэн регресс тест
бичиж, алдааг засахаас өмнө тест унаж байгааг баталсан.
Алдааг зассаны дараа бүх 18 тест амжилттай ажиллаж,
4095 дараалалд инвариантын зөрчил илрээгүй.
Bounded Model Checking нь хязгаарлагдмал гүнд
баталгаажуулалт хийдэг тул системийг бүхэлд нь
алдаагүй гэж дүгнэх боломжгүй.
TLA+ зэрэг формаль баталгаажуулалтын хэрэгсэл нь
энэ лабораторийн Model Checker-ийн санааг илүү
нарийн төвөгтэй системд өргөжүүлж, төлөв,
шилжилт болон инвариантуудыг системтэйгээр
загварчилж шалгах боломж олгодог.


