package com.example.pertemuan14.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pertemuan14.modeldata.DetailSiswa
import com.example.pertemuan14.modeldata.toDetailSiswa
import com.example.pertemuan14.repositori.RepositorySiswa
import com.example.pertemuan14.view.route.DestinasiDetail
import kotlinx.coroutines.launch

sealed interface ItemDetailsUiState {
    data class Success(val detailSiswa: DetailSiswa) : ItemDetailsUiState
    object Error : ItemDetailsUiState
    object Loading : ItemDetailsUiState
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {

    private val idSiswa: Long = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUiSiswa: ItemDetailsUiState by mutableStateOf(ItemDetailsUiState.Loading)
        private set

    init {
        getSiswaById()
    }

    fun getSiswaById() {
        viewModelScope.launch {
            statusUiSiswa = ItemDetailsUiState.Loading
            statusUiSiswa = try {
                val siswa = repositorySiswa.getSatuSiswa(idSiswa)
                if (siswa != null) {
                    ItemDetailsUiState.Success(siswa.toDetailSiswa())
                } else {
                    ItemDetailsUiState.Error
                }
            } catch (e: Exception) {
                ItemDetailsUiState.Error
            }
        }
    }

    suspend fun deleteSiswa() {
        repositorySiswa.hapusSatuSiswa(idSiswa)
    }
}
