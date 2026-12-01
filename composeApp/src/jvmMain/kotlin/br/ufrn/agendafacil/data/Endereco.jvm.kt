package br.ufrn.agendafacil.data

// No desktop, AGENDA_API troca o endereço (serve para demonstrar as falhas de rede).
actual val enderecoDaApi: String = System.getenv("AGENDA_API") ?: ENDERECO_BRASIL_API
