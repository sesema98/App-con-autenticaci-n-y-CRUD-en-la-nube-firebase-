package com.serva.laboratorio12_serva.firestore

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.serva.laboratorio12_serva.model.Curso

object FirestoreManager {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private fun userCoursesCollection() =
        firestore.collection("users")
            .document(auth.currentUser!!.uid)
            .collection("courses")

    fun getCoursesRealtime(onDataChange: (List<Curso>) -> Unit) {
        userCoursesCollection()
            .addSnapshotListener { snapshot, _ ->
                val cursos = snapshot?.toObjects(Curso::class.java) ?: emptyList()
                onDataChange(cursos)
            }
    }

    fun addCourse(curso: Curso) {
        val docRef = userCoursesCollection().document()
        val cursoConId = curso.copy(id = docRef.id)
        docRef.set(cursoConId)
    }

    fun updateCourse(curso: Curso) {
        userCoursesCollection().document(curso.id).set(curso)
    }

    fun deleteCourse(id: String) {
        userCoursesCollection().document(id).delete()
    }
}
