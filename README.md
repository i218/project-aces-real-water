# Project Aces — Real Water Aircraft Compatibility

Мод `AcesRealWaterCompatibility` для Project Zomboid Build 42.22 и 42.23. Нужны Real Water и Zombie Buddy. На выделенном сервере и клиентах используется один набор модов. Стенд проверен с Real Water 1.0.6 и Project Zomboid 42.23.0 (Steam build 27379912).

## Зачем нужен аддон после Real Water 1.0.6

В [версии 1.0.6](https://steamcommunity.com/sharedfiles/filedetails/changelog/3832474484) Real Water добавил проверку высоты для всех машин и летательных аппаратов. В `RwVehicles.update` при `jniTransform.origin.y / sqrt(6) > 0.75` мод удаляет состояние затопления и пропускает транспорт. На самом пороге и ниже проверка воды продолжается. Это координата физической модели в игровых этажах. Она может отличаться от высоты на приборе и расстояния до воды.

Фильтр исключает зарегистрированные борта из автомобильного обновления Real Water при любой высоте. Пролёт, руление и контакт с водой остаются в ведении игрового транспорта и авиационного мода. Если авиамод не моделирует приводнение, аддон не добавляет его сам. Ранее нанесённый урон сохраняется.

## Поддерживаемые авиамоды

Весь список работает при установке соответствующего авиамода и Real Water Aircraft Compatibility.

- [Project Aces - F-16CM Block 40 Fighting Falcon](https://steamcommunity.com/sharedfiles/filedetails/?id=3824481785)
- Project Aces - Dassault Rafale B (local build)
- [Cessna 172 Plane Pack](https://steamcommunity.com/sharedfiles/filedetails/?id=3794278331) (Cessna 172, PA-18 Super Cub and Midwest Hornet)
- [MiG-29 Jet](https://steamcommunity.com/sharedfiles/filedetails/?id=3790837432)
- [UH-1B Helicopter](https://steamcommunity.com/sharedfiles/filedetails/?id=3409723807) by User
- [MH-92 Nightfang](https://steamcommunity.com/sharedfiles/filedetails/?id=3786074122)
- [AH-1 SuperCobra](https://steamcommunity.com/sharedfiles/filedetails/?id=3814489502)
- [Scrap Copters](https://steamcommunity.com/sharedfiles/filedetails/?id=3824297397) (Scrap Minicopter)
- [Chinook](https://steamcommunity.com/sharedfiles/filedetails/?id=3811987208)
- [Black Hawk](https://steamcommunity.com/sharedfiles/filedetails/?id=3813112276)
- [UH-1 Huey](https://steamcommunity.com/sharedfiles/filedetails/?id=3821934230) by Kafeena
- [Little Bird](https://steamcommunity.com/sharedfiles/filedetails/?id=3807588367)
- [Gyrocopters](https://steamcommunity.com/sharedfiles/filedetails/?id=3819451599) (factory and homemade)
- [LV-93 Business Jet](https://steamcommunity.com/sharedfiles/filedetails/?id=3822736890)
- [Project A-Life — вертолёты NPC](https://steamcommunity.com/sharedfiles/filedetails/?id=3803984183)
- [Cirrus SF50 Vision Jet (ранее Cumulus Sparrow)](https://steamcommunity.com/sharedfiles/filedetails/?id=3842315345)
- [FTZ Helicopters](https://steamcommunity.com/sharedfiles/filedetails/?id=3825500218) (Hummingbird, Orca and Hellcat, all 12 liveries)

Аддон также читает реестры Project Aces Core и AviationCore. Начиная с Core 0.0.245 и Highway 0.0.43, новые борта Highway подхватываются автоматически, если оба мода включены.

Для стороннего мода достаточно вызвать из общего Lua-кода `AcesRealWaterRegisterAircraft("Module.VehicleScript")`, если функция доступна. Передаётся полный ID скрипта транспорта. Клиент и сервер регистрируют одинаковые ID.

Core 0.0.229 передаёт обход этому аддону. Для обновления сборки с Real Water включи аддон вместе с обновлённым Core.

Сборка через `build.ps1` использует установленный JAR игры, Zombie Buddy и JDK 25. В игровой пакет входят только `Contents`, `preview.png` и метаданные Workshop.

## Проверка на 42.23

Для запуска из корня репозитория укажите каталог игры, установленный JDK 25 и пути к двум JAR зависимостей. По умолчанию проверяется JAR аддона из `Contents`. Параметр `-AddonJar` позволяет проверить установленную копию.

```powershell
./tests/Check.ps1 -GameDirectory $game -JdkDirectory $jdk -ZombieBuddyJar $buddyJar -RealWaterJar $waterJar
```

Сценарий создаёт временный каталог, копирует туда штатную `stdlib.lua`, компилирует тест и собирает агент Java. Открывать игру и загружать сохранение не нужно.

- До применения фильтра стенд проверяет, дошёл ли Cessna 172 до классификации транспорта на высотах 0,74, 0,75 и 0,76 этажа.
- После применения фильтра через преобразователь Zombie Buddy проверяются F‑16, Rafale B, Cessna 172, UH‑1B, Cirrus SF50, оба вертолёта Project A-Life, Hellcat и регистрация сторонней модели в режимах одиночной игры, клиента и сервера. Тест проверяет очистку состояния Real Water и доступность бортов для остальных систем.
- В смешанной группе Real Water продолжает обрабатывать автомобиль. Отдельно проверяется выход из фильтра при исключении.

Стенд использует настоящие JAR и тестовые объекты транспорта. В отдельной JVM запрос квадрата карты возвращает null. Проверка охватывает фильтрацию и переключение флагов сетевых режимов. Полёт над водой, реальный урон и сетевую сессию нужно проверять в игре.

[Описания Steam на трёх языках](docs/steam/) содержат один блок идентификаторов. В `workshop.txt` он опущен, поскольку игровой загрузчик добавляет его сам.

[Условия использования](Contents/mods/AcesRealWaterCompatibility/common/info.license).
