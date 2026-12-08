package com.example.ternakku.data.repository

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.toModel
import com.example.ternakku.data.model.toRequest
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.apiCall

class KatalogRepository(private val api: ApiService) {

    suspend fun getHewanList(): List<Hewan> = apiCall {
        api.getHewanList().data.map { it.toModel() }
    }

    suspend fun getHewanById(id: Int): Hewan = apiCall {
        api.getHewanById(id).data.toModel()
    }

    suspend fun createHewan(payload: Hewan): Hewan = apiCall {
        api.createHewan(payload.toRequest()).data.toModel()
    }

    suspend fun updateHewan(id: Int, payload: Hewan): Hewan = apiCall {
        api.updateHewan(id, payload.toRequest()).data.toModel()
    }

    suspend fun deleteHewan(id: Int): String = apiCall {
        api.deleteHewan(id).message ?: "Data hewan berhasil dihapus"
    }
}
