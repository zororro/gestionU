@extends('layouts.app')

@section('title', 'Liste des étudiants')

@section('content')
    <div class="card">
        <h1>Liste des étudiants</h1>
        <p>Recherchez un étudiant par son nom, son prénom, son matricule ou son e-mail.</p>

        <div class="actions-row">
            <a href="{{ route('etudiants.create') }}" class="btn btn-primary">Ajouter un étudiant</a>
        </div>

        <form action="{{ route('etudiants.index') }}" method="GET" class="search-bar">
            <input
                type="text"
                name="q"
                value="{{ $q }}"
                class="form-control"
                placeholder="Rechercher par nom, prénom, matricule ou e-mail..."
                aria-label="Recherche étudiant"
            >
            <button type="submit" class="btn btn-primary">Rechercher</button>
            @if ($q !== '')
                <a href="{{ route('etudiants.index') }}" class="btn btn-secondary">Réinitialiser</a>
            @endif
        </form>

        @if ($etudiants->isEmpty())
            <p>Aucun étudiant trouvé{{ $q !== '' ? ' pour « ' . $q . ' »' : '' }}.</p>
        @else
            <div class="table-wrapper">
                <table>
                    <thead>
                        <tr>
                            <th>Matricule</th>
                            <th>Nom</th>
                            <th>Prénom</th>
                            <th>Filière</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        @foreach ($etudiants as $etudiant)
                            <tr>
                                <td><span class="badge">{{ $etudiant->matricule }}</span></td>
                                <td>{{ $etudiant->nom }}</td>
                                <td>{{ $etudiant->prenom }}</td>
                                <td>{{ $etudiant->filiere->nom ?? 'Non renseignée' }}</td>
                                <td>
                                    <a href="{{ route('etudiants.show', $etudiant) }}" class="btn btn-primary btn-sm">
                                        Détails
                                    </a>
                                </td>
                            </tr>
                        @endforeach
                    </tbody>
                </table>
            </div>

            <div class="pagination-wrap">
                {{ $etudiants->links('partials.pagination') }}
            </div>
        @endif
    </div>
@endsection
