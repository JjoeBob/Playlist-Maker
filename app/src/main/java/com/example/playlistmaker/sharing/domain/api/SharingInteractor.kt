package com.example.playlistmaker.sharing.domain.api

interface SharingInteractor {
    fun openAgreement()
    fun shareApp()
    fun openSupport()
    fun sharePlaylist(text: String)
}