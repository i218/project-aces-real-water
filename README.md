# Project Aces — Real Water Aircraft Compatibility

Мод `AcesRealWaterCompatibility` для Build 42.22. Нужны Real Water и Zombie Buddy. На выделенном сервере и клиентах используется один набор модов. Java-патч проверяется против установленного Real Water 1.0.5.

Фильтр исключает зарегистрированные борта из автомобильного обновления Real Water при любой высоте. Пролёт, руление и контакт с водой остаются в ведении игрового транспорта и авиационного мода. Если авиамод не моделирует приводнение, аддон не добавляет его сам. Ранее нанесённый урон сохраняется.

Встроенный каталог охватывает F‑16, Rafale B, Cessna 172, PA‑18, Midwest Hornet, МиГ‑29, UH‑1B, UH‑1, MH‑92, AH‑1, Scrap Minicopter, Chinook, Black Hawk, Little Bird, Gyrocopter, Homemade Gyro и LV93. Дополнительные типы импортируются из реестров Project Aces Core и AviationCore. Сгоревшие декорации, отдельные кресла, баки и перевозчики следует оставлять за пределами реестра.

Для стороннего мода достаточно вызвать из общего Lua-кода `AcesRealWaterRegisterAircraft("Module.VehicleScript")`, если функция доступна. Передаётся полный ID скрипта транспорта. Клиент и сервер регистрируют одинаковые ID.

Core 0.0.229 передаёт обход этому аддону. Для обновления сборки с Real Water включи аддон вместе с обновлённым Core.

Сборка через `build.ps1` использует установленный JAR игры, Zombie Buddy и JDK 25. В игровой пакет входят только `Contents`, `preview.png` и метаданные Workshop.

[Условия использования](Contents/mods/AcesRealWaterCompatibility/common/info.license).
