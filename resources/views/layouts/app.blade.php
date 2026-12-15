<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>@yield('title', 'gestionU') - Gestion Universitaire</title>
    <link rel="stylesheet" href="{{ asset('css/style.css') }}">
</head>
<body>
    <nav class="navbar">
        <div class="navbar-container">
            <a href="{{ route('home') }}" class="navbar-brand">gestionU</a>

            <label for="navbar-menu-toggle" class="navbar-menu-button" aria-label="Afficher le menu">
                <span aria-hidden="true">☰</span>
                <span>Menu</span>
            </label>
            <input id="navbar-menu-toggle" class="navbar-menu-toggle" type="checkbox" aria-label="Afficher le menu">

            <div class="navbar-links">
                <a href="{{ route('home') }}" class="nav-link {{ request()->routeIs('home') ? 'active' : '' }}">
                    Accueil
                </a>
                <a href="{{ route('filieres.index') }}" class="nav-link {{ request()->routeIs('filieres.*') ? 'active' : '' }}">
                    Filières
                </a>
                <a href="{{ route('etudiants.index') }}" class="nav-link {{ request()->routeIs('etudiants.*') ? 'active' : '' }}">
                    Recherche
                </a>

                <form action="{{ route('etudiants.index') }}" method="GET" class="navbar-search" role="search">
                    <input
                        type="text"
                        name="q"
                        value="{{ request('q') }}"
                        placeholder="Nom, prénom, matricule..."
                        aria-label="Rechercher un étudiant"
                    >
                    <button type="submit">OK</button>
                </form>

                @guest
                    <a href="{{ route('login') }}" class="nav-link {{ request()->routeIs('login') ? 'active' : '' }}">
                        Connexion
                    </a>
                    <a href="{{ route('register') }}" class="nav-link {{ request()->routeIs('register') ? 'active' : '' }}">
                        Inscription
                    </a>
                @endguest

                @auth
                    <span class="nav-user">Bonjour, {{ auth()->user()->name }}</span>
                    <form action="{{ route('logout') }}" method="POST" style="display: inline;">
                        @csrf
                        <button type="submit" class="btn-logout">Déconnexion</button>
                    </form>
                @endauth
            </div>
        </div>
    </nav>

    <main class="container">
        @if (session('success'))
            <div class="alert alert-success">
                {{ session('success') }}
            </div>
        @endif

        @if (session('error'))
            <div class="alert alert-error">
                {{ session('error') }}
            </div>
        @endif

        @yield('content')
    </main>

    <footer class="footer">
        gestionU &copy; {{ date('Y') }} — Portail de gestion des filières et des étudiants
    </footer>
</body>
</html>
