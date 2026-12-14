@extends('layouts.app')

@section('title', 'Connexion')

@section('content')
    <div class="card form-card">
        <h1>Connexion</h1>
        <p>Connectez-vous pour accéder à la liste et aux détails des étudiants.</p>

        <form action="{{ route('login') }}" method="POST">
            @csrf

            <div class="form-group">
                <label for="email">Adresse e-mail</label>
                <input
                    type="email"
                    id="email"
                    name="email"
                    value="{{ old('email') }}"
                    class="form-control"
                    required
                    autofocus
                >
                @error('email')
                    <div class="field-error">{{ $message }}</div>
                @enderror
            </div>

            <div class="form-group">
                <label for="password">Mot de passe</label>
                <input
                    type="password"
                    id="password"
                    name="password"
                    class="form-control"
                    required
                >
                @error('password')
                    <div class="field-error">{{ $message }}</div>
                @enderror
            </div>

            <div class="actions-row">
                <button type="submit" class="btn btn-primary">Se connecter</button>
                <a href="{{ route('register') }}" class="btn btn-secondary">Créer un compte</a>
            </div>
        </form>
    </div>
@endsection
