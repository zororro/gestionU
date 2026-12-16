@extends('layouts.app')

@section('title', 'Détails de l\'étudiant')

@section('content')
    <div class="card">
        <h1>Détails de l'étudiant</h1>

        <div class="student-profile-photo-wrap">
            @if ($etudiant->photo)
                <img
                    class="student-profile-photo"
                    src="{{ asset('storage/'.$etudiant->photo) }}"
                    alt="Photo de {{ $etudiant->prenom }} {{ $etudiant->nom }}"
                >
            @else
                <img
                    class="student-profile-photo"
                    src="{{ asset('images/default-avatar.svg') }}"
                    alt="Photo non renseignée"
                >
            @endif
        </div>

        <div class="detail-list">
            <div class="detail-label">Matricule</div>
            <div class="detail-value"><span class="badge">{{ $etudiant->matricule }}</span></div>

            <div class="detail-label">Nom</div>
            <div class="detail-value">{{ $etudiant->nom }}</div>

            <div class="detail-label">Prénom</div>
            <div class="detail-value">{{ $etudiant->prenom }}</div>

            <div class="detail-label">Adresse e-mail</div>
            <div class="detail-value">{{ $etudiant->email ?: 'Non renseignée' }}</div>

            <div class="detail-label">Téléphone</div>
            <div class="detail-value">{{ $etudiant->telephone ?: 'Non renseigné' }}</div>

            <div class="detail-label">Date de naissance</div>
            <div class="detail-value">
                {{ $etudiant->date_naissance ? $etudiant->date_naissance->format('d/m/Y') : 'Non renseignée' }}
            </div>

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

        <form action="{{ route('etudiants.photo', $etudiant) }}" method="POST" enctype="multipart/form-data" class="photo-form">
            @csrf
            <h2>Photo d’identité</h2>
            <input type="file" name="photo" accept="image/jpeg,image/png" class="form-control" required>
            @error('photo')
                <div class="field-error">{{ $message }}</div>
            @enderror
            <button type="submit" class="btn btn-primary">Envoyer la photo</button>
        </form>
    </div>
@endsection
