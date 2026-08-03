import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";

import Login from "../pages/Login";
import Search from "../pages/Search";
import ArtistDetails from "../pages/ArtistDetails";
import AlbumDetails from "../pages/AlbumDetails";
import Player from "../pages/Player";

export default function AppRoutes() {

    return (
        <BrowserRouter>

            <Routes>

                <Route
                    path="/"
                    element={<Navigate to="/login" replace />}
                />

                <Route path="/login" element={<Login />} />

                <Route path="/search" element={<Search />} />

                <Route
                    path="/artists/:artistId"
                    element={<ArtistDetails />}
                />

                <Route
                    path="/albums/:albumId"
                    element={<AlbumDetails />}
                />

                <Route
                    path="/player/:songId"
                    element={<Player />}
                />

            </Routes>

        </BrowserRouter>
    );
}