package com.example.mycat

object CatsDatabase {
    val allCats = listOf(

        Cat(
            id = "cat4",
            name = "Фуу",
            rarity = "common",
            imageResId = R.drawable.cat4,
            description = "Обычный рыжий кот с шведскими шпротами"
        ),
        Cat(
            id = "cat5",
            name = "Мурзик",
            rarity = "common",
            imageResId = R.drawable.cat5,
            description = "Чучуть нервный"
        ),
        Cat(
            id = "cat7",
            name = "Васька",
            rarity = "common",
            imageResId = R.drawable.cat7,
            description = "Всегда одним глазом спатеньки"
        ),
        Cat(
            id = "cat8",
            name = "Рыжик",
            rarity = "common",
            imageResId = R.drawable.cat8,
            description = "Самый крутой на районе"
        ),
        Cat(
            id = "cat9",
            name = "Пушок",
            rarity = "common",
            imageResId = R.drawable.cat9,
            description = "Разные взгляды на жизнь"
        ),


        Cat(
            id = "cat1",
            name = "Жиробей",
            rarity = "rare",
            imageResId = R.drawable.cat1,
            description = "Милая, но пасивно-агрессивная личность",
            baseClickValue = 2
        ),
        Cat(
            id = "cat2",
            name = "Белый",
            rarity = "rare",
            imageResId = R.drawable.cat2,
            description = "Скрытый террорист пушистх тапок",
            baseClickValue = 2
        ),
        Cat(
            id = "cat3",
            name = "Тиша",
            rarity = "rare",
            imageResId = R.drawable.cat3,
            description = "Тише воды крадется к жертве",
            baseClickValue = 2
        ),


        Cat(
            id = "cat6",
            name = "Джетельмен",
            rarity = "epic",
            imageResId = R.drawable.cat6,
            description = "Всегда романтик",
            baseClickValue = 5
        ),


        Cat(
            id = "cat10",
            name = "Шерлок-кот",
            rarity = "legendary",
            imageResId = R.drawable.cat10,
            description = "Найдет любой носок",
            baseClickValue = 10
        )
    )

    fun getCatById(id: String): Cat? {
        return allCats.find { it.id == id }
    }

    fun getCatsByRarity(rarity: String): List<Cat> {
        return allCats.filter { it.rarity == rarity }
    }
}