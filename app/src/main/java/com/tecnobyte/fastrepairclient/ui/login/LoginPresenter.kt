package com.tecnobyte.fastrepairclient.ui.login

import com.tecnobyte.fastrepairclient.data.PrefsManager
import com.tecnobyte.fastrepairclient.ui.LoginContract

class LoginPresenter(private val view: LoginContract.View, private val prefs: PrefsManager) : LoginContract.Presenter {
    override fun onLoginClicked(nombre: String, pass: String) {
        if(nombre.isEmpty() || pass.isEmpty()) {
            view.showError("Campos vacíos")
            return
        }
        // Aquí idArea simulado, luego viene de tu login real
        val idAreaFake = 1
        prefs.saveLogin(nombre, idAreaFake, pass)
        view.navigateToHome(nombre)
    }
    override fun onCancelClicked() { view.clearFields() }
}
