package com.example.data.exercises

import com.example.data.local.entity.ExerciseEntity

object ExerciseCatalog {

    val allBuiltInExercises: List<ExerciseEntity> by lazy {
        val list = mutableListOf<ExerciseEntity>()
        list.addAll(ChestExercises.all)
        list.addAll(BackExercises.all)
        list.addAll(ShoulderExercises.all)
        list.addAll(ArmExercises.all)
        list.addAll(TricepExercises.all)
        list.addAll(ForearmExercises.all)
        list.addAll(QuadExercises.all)
        list.addAll(HamstringExercises.all)
        list.addAll(GluteExercises.all)
        list.addAll(CalfExercises.all)
        list.addAll(CoreExercises.all)
        list.addAll(CompoundExercises.all)
        list.addAll(CardioExercises.all)
        list.addAll(PlyometricExercises.all)
        list.addAll(MobilityExercises.all)
        list
    }

    val categories: List<String> = listOf(
        "All",
        "Chest",
        "Back",
        "Shoulders",
        "Biceps",
        "Triceps",
        "Forearms",
        "Quadriceps",
        "Hamstrings",
        "Glutes",
        "Calves",
        "Core",
        "Full-Body / Compound",
        "Cardio / Conditioning",
        "Plyometrics / Athletic",
        "Mobility / Stretching"
    )

    val equipmentList: List<String> = listOf(
        "All Equipment",
        "Barbell",
        "Dumbbell",
        "Cable",
        "Machine",
        "Bodyweight",
        "Kettlebell",
        "Resistance Band",
        "Suspension",
        "Other"
    )

    private val byIdMap: Map<String, ExerciseEntity> by lazy {
        allBuiltInExercises.associateBy { it.id }
    }

    fun findById(id: String): ExerciseEntity? = byIdMap[id]

    fun search(
        query: String = "",
        category: String? = null,
        equipment: String? = null,
        movementType: String? = null
    ): List<ExerciseEntity> {
        val q = query.trim().lowercase()
        return allBuiltInExercises.filter { ex ->
            val matchesQuery = q.isEmpty() ||
                ex.name.lowercase().contains(q) ||
                ex.muscleGroup.lowercase().contains(q) ||
                ex.primaryMuscle.lowercase().contains(q) ||
                ex.secondaryMuscles.lowercase().contains(q) ||
                ex.aliases.lowercase().contains(q) ||
                ex.category.lowercase().contains(q)

            val matchesCategory = category.isNullOrBlank() || category == "All" ||
                ex.category.equals(category, ignoreCase = true) ||
                ex.muscleGroup.equals(category, ignoreCase = true)

            val matchesEquipment = equipment.isNullOrBlank() || equipment == "All Equipment" ||
                ex.equipment.equals(equipment, ignoreCase = true)

            val matchesMovement = movementType.isNullOrBlank() || movementType == "All" ||
                ex.movementType.equals(movementType, ignoreCase = true)

            matchesQuery && matchesCategory && matchesEquipment && matchesMovement
        }
    }
}
