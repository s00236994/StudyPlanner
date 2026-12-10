package com.example.studyplanner.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.studyplanner.StudyPlannerApplication
import com.example.studyplanner.ui.assignment.AssignmentDetailsViewModel
import com.example.studyplanner.ui.assignment.AssignmentEditViewModel
import com.example.studyplanner.ui.assignment.AssignmentEntryViewModel
import com.example.studyplanner.ui.focus.FocusViewModel
import com.example.studyplanner.ui.home.HomeViewModel
import com.example.studyplanner.ui.module.ModuleEditViewModel
import com.example.studyplanner.ui.module.ModuleEntryViewModel
import com.example.studyplanner.ui.module.ModulesViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            ModulesViewModel(studyPlannerApplication().container.studyPlannerRepository)
        }
        initializer {
            ModuleEntryViewModel(studyPlannerApplication().container.studyPlannerRepository)
        }
        initializer {
            AssignmentEntryViewModel(
                studyPlannerApplication().container.studyPlannerRepository,
                studyPlannerApplication().container.reminderRepository
            )
        }
        initializer {
            HomeViewModel(studyPlannerApplication().container.studyPlannerRepository)
        }
        initializer {
            AssignmentDetailsViewModel(
                this.createSavedStateHandle(),
                studyPlannerApplication().container.studyPlannerRepository
            )
        }
        initializer {
            AssignmentEditViewModel(
                this.createSavedStateHandle(),
                studyPlannerApplication().container.studyPlannerRepository
            )
        }
        initializer {
            ModuleEditViewModel(
                this.createSavedStateHandle(),
                studyPlannerApplication().container.studyPlannerRepository
            )
        }
        initializer {
            FocusViewModel(
                this.createSavedStateHandle(),
                studyPlannerApplication().container.studyPlannerRepository
            )
        }
    }
}

fun CreationExtras.studyPlannerApplication(): StudyPlannerApplication =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as StudyPlannerApplication)