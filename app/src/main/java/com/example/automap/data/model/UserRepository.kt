package com.example.automap.data

import android.content.Context
import com.example.automap.data.model.Activity
import com.example.automap.data.model.User
import com.yandex.mapkit.geometry.Point
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserRepository(context: Context) {
    private val dao = DatabaseProvider.getDatabase(context).activityDao()

    fun getUsers(): List<User> {
        return listOf(
            User("1", "Сергей", "ВАЗ 2105", Point(56.326887, 44.005986)),
            User("2", "Петр", "ВАЗ 2113", Point(56.241512, 43.861245)),
            User("3", "Роман", "ВАЗ 2112", Point(56.351420, 43.864890)),
            User("4", "Александр", "ВАЗ 2115", Point(56.359240, 41.318650)),
            User("5", "Руслан", "Hyndai Sonata", Point(56.288734, 43.936510)),
            User("6", "Нуриддин", "Kia Rio", Point(56.298115, 44.041820))
        )
    }

    fun getActivitiesFlow(): Flow<List<Activity>> {
        return dao.getAll().map { entities ->
            entities.map { entity ->
                Activity(
                    id = entity.id,
                    title = entity.title,
                    description = entity.description,
                    location = Point(entity.latitude, entity.longitude)
                )
            }
        }
    }

    suspend fun addActivity(activity: Activity) {
        dao.insert(
            ActivityEntity(
                id = activity.id,
                title = activity.title,
                description = activity.description,
                latitude = activity.location.latitude,
                longitude = activity.location.longitude
            )
        )
    }
}