@extends('layouts.app')

@section('title', 'Accueil')

@section('content')
    <div class="card">
        <h1>Bienvenue sur gestionU</h1>
        <p>
            Portail de gestion universitaire permettant de consulter les filières,
            de rechercher des étudiants par nom, prénom ou matricule et d'afficher leurs informations détaillées.
        </p>

        <div class="stats-grid">
            <div class="stat-box">
                <div class="stat-value">{{ $nbFilieres }}</div>
                <div class="stat-label">Filières enregistrées</div>
            </div>
            <div class="stat-box">
                <div class="stat-value">{{ $nbEtudiants }}</div>
                <div class="stat-label">Étudiants enregistrés</div>
            </div>
        </div>

        <div class="actions-row">
            @auth
                <a href="{{ route('etudiants.index') }}" class="btn btn-primary">Rechercher un étudiant</a>
                <a href="{{ route('filieres.index') }}" class="btn btn-secondary">Voir les filières</a>
            @else
                <a href="{{ route('login') }}" class="btn btn-primary">Connexion</a>
                <a href="{{ route('register') }}" class="btn btn-secondary">Inscription</a>
                <a href="{{ route('filieres.index') }}" class="btn btn-secondary">Voir les filières</a>
            @endauth
        </div>
    </div>
@endsection
