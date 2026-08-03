#!/bin/bash

# ===========================
# Create Directories
# ===========================

mkdir -p api
mkdir -p components
mkdir -p pages
mkdir -p hooks
mkdir -p services
mkdir -p routes

# ===========================
# Create API Files
# ===========================

touch api/authApi.js
touch api/catalogApi.js

# ===========================
# Create Component Files
# ===========================

touch components/Navbar.jsx
touch components/SearchBar.jsx
touch components/SongCard.jsx
touch components/AlbumCard.jsx
touch components/ArtistCard.jsx

# ===========================
# Create Page Files
# ===========================

touch pages/Login.jsx
touch pages/Search.jsx
touch pages/ArtistDetails.jsx
touch pages/AlbumDetails.jsx
touch pages/Player.jsx

# ===========================
# Create Hooks Placeholder
# ===========================

touch hooks/.gitkeep

# ===========================
# Create Services Placeholder
# ===========================

touch services/.gitkeep

# ===========================
# Create Routes
# ===========================

touch routes/AppRoutes.jsx

# ===========================
# Root App
# ===========================

touch App.jsx

echo "✅ React project structure created successfully."