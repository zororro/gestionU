<div class="form-group">
    <label for="matricule">Matricule</label>
    <input
        type="text"
        id="matricule"
        name="matricule"
        value="{{ old('matricule', $etudiant->matricule ?? '') }}"
        class="form-control"
        maxlength="50"
        required
        autofocus
    >
    @error('matricule')
        <div class="field-error">{{ $message }}</div>
    @enderror
</div>

<div class="form-group">
    <label for="nom">Nom</label>
    <input
        type="text"
        id="nom"
        name="nom"
        value="{{ old('nom', $etudiant->nom ?? '') }}"
        class="form-control"
        maxlength="100"
        required
    >
    @error('nom')
        <div class="field-error">{{ $message }}</div>
    @enderror
</div>

<div class="form-group">
    <label for="prenom">Prénom</label>
    <input
        type="text"
        id="prenom"
        name="prenom"
        value="{{ old('prenom', $etudiant->prenom ?? '') }}"
        class="form-control"
        maxlength="100"
        required
    >
    @error('prenom')
        <div class="field-error">{{ $message }}</div>
    @enderror
</div>

<div class="form-group">
    <label for="email">Adresse e-mail</label>
    <input
        type="email"
        id="email"
        name="email"
        value="{{ old('email', $etudiant->email ?? '') }}"
        class="form-control"
        maxlength="150"
        required
    >
    @error('email')
        <div class="field-error">{{ $message }}</div>
    @enderror
</div>

<div class="form-group">
    <label for="telephone">Téléphone</label>
    <input
        type="text"
        id="telephone"
        name="telephone"
        value="{{ old('telephone', $etudiant->telephone ?? '') }}"
        class="form-control"
        maxlength="30"
    >
    @error('telephone')
        <div class="field-error">{{ $message }}</div>
    @enderror
</div>

<div class="form-group">
    <label for="date_naissance">Date de naissance</label>
    <input
        type="date"
        id="date_naissance"
        name="date_naissance"
        value="{{ old('date_naissance', isset($etudiant) && $etudiant->date_naissance ? $etudiant->date_naissance->format('Y-m-d') : '') }}"
        class="form-control"
    >
    @error('date_naissance')
        <div class="field-error">{{ $message }}</div>
    @enderror
</div>

<div class="form-group">
    <label for="filiere_id">Filière</label>
    <select
        id="filiere_id"
        name="filiere_id"
        class="form-control"
        required
    >
        <option value="">Choisir une filière</option>
        @foreach ($filieres as $filiere)
            <option
                value="{{ $filiere->id }}"
                @selected((string) old('filiere_id', $etudiant->filiere_id ?? '') === (string) $filiere->id)
            >
                {{ $filiere->nom }} ({{ $filiere->code }})
            </option>
        @endforeach
    </select>
    @error('filiere_id')
        <div class="field-error">{{ $message }}</div>
    @enderror
</div>
