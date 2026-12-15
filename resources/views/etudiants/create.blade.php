@extends('layouts.app')

@section('title', 'Ajouter un étudiant')

@section('content')
    <div class="card form-card">
        <h1>Ajouter un étudiant</h1>
        <p>Renseignez les informations principales de l’étudiant.</p>

        <form action="{{ route('etudiants.store') }}" method="POST">
            @csrf

            @include('etudiants.partials.form', ['buttonLabel' => 'Ajouter'])

            <div class="actions-row">
                <button type="submit" class="btn btn-primary">Ajouter</button>
                <a href="{{ route('etudiants.index') }}" class="btn btn-secondary">Annuler</a>
            </div>
        </form>
    </div>
@endsection
