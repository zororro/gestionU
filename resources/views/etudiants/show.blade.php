@extends('layouts.app')

@section('title', 'Détails de l\'étudiant')

@section('content')
    <div class="card">
        <h1>Détails de l'étudiant</h1>

        <div class="detail-list">
            <div class="detail-label">Matricule</div>
            <div class="detail-value"><span class="badge">{{ $etudiant->matricule }}</span></div>

            <div class="detail-label">Nom</div>
            <div class="detail-value">{{ $etudiant->nom }}</div>

            <div class="detail-label">Prénom</div>
            <div class="detail-value">{{ $etudiant->prenom }}</div>

            <div class="detail-label">Filière</div>
            <div class="detail-value">
                @if ($etudiant->filiere)
                    {{ $etudiant->filiere->nom }} ({{ $etudiant->filiere->code }})
                    @if ($etudiant->filiere->description)
                        — {{ $etudiant->filiere->description }}
                    @endif
                @else
                    Non renseignée
                @endif
            </div>
        </div>

        <div class="actions-row">
            <a href="{{ route('etudiants.index') }}" class="btn btn-secondary">Retour à la liste</a>
            <a href="{{ route('etudiants.edit', $etudiant) }}" class="btn btn-primary">Modifier</a>
        </div>
    </div>
@endsection
