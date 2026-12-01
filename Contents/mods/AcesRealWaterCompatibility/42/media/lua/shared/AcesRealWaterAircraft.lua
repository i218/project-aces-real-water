local nextScan=0

local function importRegistries()
    if not AcesRealWaterRegisterAircraft then return end
    local now=getTimestampMs()
    if now<nextScan and nextScan-now<=1000 then return end
    nextScan=now+1000

    local aces=VSC and VSC.Registry and VSC.Registry.vehicles
    if aces then
        for script in pairs(aces) do AcesRealWaterRegisterAircraft(script) end
    end
    local registry=AviationCore and AviationCore.AircraftRegistry
    if registry and registry.GetRegisteredAircraft then
        for _,entry in ipairs(registry.GetRegisteredAircraft()) do
            AcesRealWaterRegisterAircraft(entry.vehicleScript)
        end
    end
end

Events.OnTick.Add(importRegistries)
