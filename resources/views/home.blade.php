@extends('layouts.app')

@section('title', 'Accueil')

@section('content')
    <section class="home-hero">
        <div class="home-hero-content">
            <span class="eyebrow">PORTAIL UNIVERSITAIRE</span>
            <h1>Bienvenue sur <span>gestionU</span></h1>
            <p>
                Toutes les informations de votre université, réunies dans un espace simple :
                explorez les filières et trouvez rapidement un étudiant.
            </p>

            <div class="actions-row">
                @auth
                    <a href="{{ route('etudiants.index') }}" class="btn btn-primary">Rechercher un étudiant</a>
                    <a href="{{ route('filieres.index') }}" class="btn btn-light">Voir les filières</a>
                @else
                    <a href="{{ route('register') }}" class="btn btn-primary">Créer un compte</a>
                    <a href="{{ route('filieres.index') }}" class="btn btn-light">Découvrir les filières</a>
                @endauth
            </div>
        </div>
        <div class="hero-mark" aria-hidden="true">U</div>
    </section>

    <section class="stats-grid" aria-label="Chiffres clés">
        <div class="stat-box">
            <span class="stat-icon" aria-hidden="true">◎</span>
            <div>
                <div class="stat-value">{{ number_format($nbEtudiants, 0, ',', ' ') }}</div>
                <div class="stat-label">Étudiants inscrits</div>
            </div>
        </div>
        <div class="stat-box">
            <span class="stat-icon" aria-hidden="true">▤</span>
            <div>
                <div class="stat-value">{{ number_format($nbFilieres, 0, ',', ' ') }}</div>
                <div class="stat-label">Filières disponibles</div>
            </div>
        </div>
    </section>

    @auth
        <section class="recent-section">
            <div class="section-heading">
                <div>
                    <span class="eyebrow">ANNUAIRE</span>
                    <h2>Étudiants récemment ajoutés</h2>
                </div>
                <a href="{{ route('etudiants.index') }}" class="text-link">Tout l’annuaire <span aria-hidden="true">→</span></a>
            </div>

            @if ($derniersEtudiants->isEmpty())
                <div class="empty-state">Aucun étudiant n’est encore enregistré.</div>
            @else
                <div class="student-grid">
                    @foreach ($derniersEtudiants as $etudiant)
                        <a href="{{ route('etudiants.show', $etudiant) }}" class="student-card">
                            <span class="student-avatar" aria-hidden="true">
                                {{ mb_substr($etudiant->prenom, 0, 1) }}{{ mb_substr($etudiant->nom, 0, 1) }}
                            </span>
                            <span class="student-card-info">
                                <strong>{{ $etudiant->prenom }} {{ $etudiant->nom }}</strong>
                                <span>{{ $etudiant->matricule }}</span>
                                <span>{{ $etudiant->filiere?->nom ?? 'Filière non renseignée' }}</span>
                            </span>
                            <span class="student-arrow" aria-hidden="true">→</span>
                        </a>
                    @endforeach
                </div>
            @endif
        </section>
    @endauth
@endsection
