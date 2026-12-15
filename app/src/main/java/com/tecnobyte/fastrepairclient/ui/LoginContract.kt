package com.tecnobyte.fastrepairclient.ui

interface LoginContract {
    interface View{
        fun showError(msg: String)
        fun navigateToHome(nombre: String)
        fun clearFields()
    }
    interface Presenter{
        fun onLoginClicked(nombre: String, pass: String)
        fun onCancelClicked()
    }
}