package br.dev.singular.overview.domain.model

data class Credits(
    val cast: List<Person> = emptyList(),
    val crew: List<Person> = emptyList(),
    val guests: List<Person> = emptyList(),
)
