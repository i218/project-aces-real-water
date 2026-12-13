# Project Aces — Real Water Aircraft Compatibility

Мод `AcesRealWaterCompatibility` для Build 42.22. Нужны Real Water и Zombie Buddy. На выделенном сервере и клиентах используется один набор модов. Java-патч проверяется против установленного Real Water 1.0.5.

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
- [Cumulus Sparrow](https://steamcommunity.com/sharedfiles/filedetails/?id=3842315345)
- [FTZ Helicopters](https://steamcommunity.com/sharedfiles/filedetails/?id=3825500218) (Hummingbird, Orca and Hellcat, all 12 liveries)

Аддон также читает реестры Project Aces Core и AviationCore. Начиная с Core 0.0.245 и Highway 0.0.43, новые борта Highway подхватываются автоматически, если оба мода включены.

Для стороннего мода достаточно вызвать из общего Lua-кода `AcesRealWaterRegisterAircraft("Module.VehicleScript")`, если функция доступна. Передаётся полный ID скрипта транспорта. Клиент и сервер регистрируют одинаковые ID.

Core 0.0.229 передаёт обход этому аддону. Для обновления сборки с Real Water включи аддон вместе с обновлённым Core.

Сборка через `build.ps1` использует установленный JAR игры, Zombie Buddy и JDK 25. В игровой пакет входят только `Contents`, `preview.png` и метаданные Workshop.

[Условия использования](Contents/mods/AcesRealWaterCompatibility/common/info.license).
