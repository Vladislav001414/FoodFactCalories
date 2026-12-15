package com.example.foodfactcalories.data.mappers

import com.example.foodfactcalories.data.local.entities.WaterEntity
import com.example.foodfactcalories.domain.model.WaterItem


fun List<WaterEntity>.toWaterItemList() : List<WaterItem>{
    return this.map { item ->
        WaterItem(
            id = item.id,
            date = item.date,
            time = item.time,
            volume = item.volume
        )
    }
}