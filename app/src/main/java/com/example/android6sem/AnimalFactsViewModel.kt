package com.example.android6sem

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.random.Random

class AnimalFactViewModel : ViewModel() {

    private val facts = listOf(
        "Сердце синего кита весит около 180 кг.",
        "У осьминога три сердца.",
        "Жираф может чистить уши своим языком.",
        "Кошки спят около 70% своей жизни.",
        "Муравьи никогда не спят.",
        "Слоны умеют узнавать себя в зеркале.",
        "У коровы четыре желудка.",
        "Пингвины делают предложения с помощью камешка.",
        "У акулы нет костей — только хрящи.",
        "Летучие мыши — единственные млекопитающие, которые умеют летать.",
        "У тигра полосы не только на шерсти, но и на коже.",
        "Дельфины дают друг другу имена."
    )

    fun getRandomFact(): Flow<String> = flow {
        val delayTime = Random.nextLong(1500, 3000)
        delay(delayTime)
        emit(facts.random())
    }
}