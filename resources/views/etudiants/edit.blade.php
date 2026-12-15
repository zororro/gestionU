@extends('layouts.app')

@section('title', 'Modifier un étudiant')

@section('content')
    <div class="card form-card">
        <h1>Modifier un étudiant</h1>
        <p>Modifiez les informations puis validez les changements.</p>

        <form action="{{ route('etudiants.update', $etudiant) }}" method="POST">
            @csrf
            @method('PUT')

            @include('etudiants.partials.form', ['buttonLabel' => 'Enregistrer'])

            <div class="actions-row">
                <button type="submit" class="btn btn-primary">Enregistrer</button>
                <a href="{{ route('etudiants.show', $etudiant) }}" class="btn btn-secondary">Annuler</a>
            </div>
        </form>
    </div>
@endsection
