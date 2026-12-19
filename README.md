# Университетская информационная система — лабораторная работа №10 (UML-моделирование)

Модель и реализация системы «Университетская информационная система» (научно-педагогический состав):
университет → факультеты → кафедры, сотрудники (административные / научные / преподаватели), проекты, курсы.

## Структура репозитория

| Путь | Содержание |
|---|---|
| `diagrams/01-use-case.puml/.png` | Диаграмма прецедентов (единая система, актёры, include/extend) |
| `diagrams/02-class-diagram.puml/.png` | Диаграмма классов (соответствует коду) |
| `diagrams/03-sequence-assign-to-project.puml/.png` | Диаграмма последовательностей для прецедента «Вовлечь сотрудника в проект» |
| `diagrams/04-state-project.puml/.png` | Диаграмма состояний класса `Project` (прецедент «Изменить состояние проекта») |
| `diagrams/05-sequence-export-diagram.puml/.png` | Последовательности для прецедентов «Экспортировать структуру в PlantUML» / «Построить диаграмму из .puml» |
| `diagrams/generated/` | Диаграмма объектов, построенная самой программой (`university-structure.puml/.png`) |
| `visual-paradigm/` | Проект Visual Paradigm (`.vpp`) — см. раздел «Visual Paradigm» |
| `src/university/` | Исходный код на Java 17+ |
| `screenshots/` | Скриншоты компиляции и выполнения |
| `run.sh`, `run.bat` | Сборка и запуск |

## Запуск

```bash
./run.sh --demo   # демо-данные и отчёт
./run.sh          # интерактивное консольное меню (ввод/вывод данных)
```
Windows: `run.bat --demo`. Требуется JDK 17+.

### Диаграммы из кода (PlantUML)
- `PumlExporter` — строит `.puml` (диаграмму объектов) по текущему состоянию `University`.
- `DiagramRenderer` — строит PNG из любого `.puml`; `plantuml.jar` скачивается `run.sh` в `lib/`
  и подключается во время выполнения. Для построения нужен Graphviz (macOS: `brew install graphviz`).
- Из меню: пункт **11** (экспорт .puml) и **12** (построить PNG). Без меню: `./run.sh --demo --export`.

## Шаги лабораторной

**Шаг 1. Классы** (существительные-кандидаты из текста): University, Faculty, Institute, Employee, ResearchAssociate,
AdministrativeEmployee, Lecturer, Project, Course. Класс ассоциации — Participation (часы участия в проекте).

**Шаг 2. Атрибуты**: name (Faculty, Institute, Course, Project), address (Institute), ssNo/name/email и счётчик
`counter` (Employee), fieldOfStudy (ResearchAssociate), id/name/hours (Course), start/end (Project), hours (Participation).

**Шаг 3. Отношения**

| Предложение из задания | Отношение |
|---|---|
| Университет состоит из факультетов | Композиция University ◆— Faculty (1..*) |
| Факультет разделён на кафедры | Композиция Faculty ◆— Institute (1..*) |
| Руководитель факультета — декан, он сотрудник | Ассоциация `leads` Employee(+dean) 1 — 0..1 Faculty |
| Есть научный и административный персонал | Обобщение Employee ← ResearchAssociate / AdministrativeEmployee |
| Научный сотрудник прикреплён хотя бы к одной кафедре | Агрегация Institute ◇— ResearchAssociate (1..* — 1..*) |
| Научный сотрудник вовлечён в проекты на N часов | Ассоциация ResearchAssociate — Project с классом ассоциации Participation(hours) |
| Научные сотрудники, ведущие курсы, — преподаватели | Обобщение ResearchAssociate ← Lecturer; ассоциация `teaches` Lecturer 1..* — 1..* Course |

**Шаг 4. Методы**: см. диаграмму классов (`attachToInstitute`, `participateIn`, `teach`, `addInstitute`, `addFaculty`,
`activate/complete/cancel`, `report` и др.).

**Шаги 5–6.** Код: `src/university`, ввод/вывод — консольное меню в `Main`. Компиляция и выполнение: `screenshots/`.

**Шаг 7.** Обратный инжиниринг (Visual Paradigm: *Tools → Code → Instant Reverse → Java*, папка `src`) даёт
диаграмму классов, соответствующую коду; в `diagrams/02-class-diagram.puml` она задана в том же виде.

**Шаг 8. Поведенческие диаграммы** — все привязаны к прецедентам диаграммы 01:

- последовательностей — «Вовлечь сотрудника в проект»; объекты — экземпляры классов, сообщения — реальные методы
  (`findEmployee`, `findProject`, `participateIn`, `isOpen`, `addParticipation`, конструктор `Participation`);
- состояний — `Project` (PLANNED → ACTIVE → COMPLETED / CANCELLED), реализовано в `Project` и `ProjectState`.

## Согласованность моделей

Прецеденты → методы класса/меню `Main`: «Принять сотрудника» (пункт 1), «Создать факультет/назначить декана» (2),
«Создать кафедру» (3), «Прикрепить к кафедре» (4), «Создать проект» (5), «Изменить состояние проекта» (6),
«Вовлечь в проект» (7), «Создать курс и назначить преподавателя» (8), «Просмотреть отчёт» (9), «Экспорт в PlantUML» (11), «Построить диаграмму» (12).
