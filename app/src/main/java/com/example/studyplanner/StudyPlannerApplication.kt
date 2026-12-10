package com.example.studyplanner

import android.app.Application
import com.example.studyplanner.data.AppContainer
import com.example.studyplanner.data.AppDataContainer

class StudyPlannerApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppDataContainer(this)
    }
}