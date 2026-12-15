@extends('layouts.app')

@section('title', 'Filières')

@section('content')
    <div class="card">
        <h1>Liste des filières</h1>
        <p>Explorez les parcours et découvrez les domaines d’études proposés par l’université.</p>

        @if ($filieres->isEmpty())
            <div class="empty-state">Aucune filière n’est encore enregistrée.</div>
        @else
            <div class="filiere-grid">
                @foreach ($filieres as $filiere)
                    <article class="filiere-card">
                        <span class="badge">{{ $filiere->code }}</span>
                        <h2>{{ $filiere->nom }}</h2>
                        <p>{{ $filiere->description ?: 'Découvrez les possibilités offertes par cette filière.' }}</p>
                        <span class="filiere-count">
                            {{ $filiere->etudiants_count }} étudiant{{ $filiere->etudiants_count === 1 ? '' : 's' }}
                        </span>
                    </article>
                @endforeach
            </div>
        @endif
    </div>
@endsection
