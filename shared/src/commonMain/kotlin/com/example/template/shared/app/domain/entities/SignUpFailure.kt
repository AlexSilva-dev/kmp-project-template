package com.example.template.shared.app.domain.entities


sealed class SignUpFailure: Failure() {
    // Erros de Validação Adicionados
    data object InvalidPassword : SignUpFailure()
    data object InvalidName : SignUpFailure()
    data object EmailAlreadyExists : SignUpFailure()
    data object InvalidEmail : SignUpFailure()
}