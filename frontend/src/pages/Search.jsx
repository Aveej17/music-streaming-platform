import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";

import { searchCatalog } from "../api/catalogApi";
import logger from "../utils/logger";



export default function Search() {
    const navigate = useNavigate();

    const [query, setQuery] = useState("");

    const [searchResponse, setSearchResponse] = useState({
        artists: [],
        albums: [],
        songs: []
    });
    useEffect(() => {
        logger.debug("[SearchPage] Search response=", searchResponse);
    }, [searchResponse]);

    const handleSearch = async (event) => {

        event.preventDefault();

        logger.info("[SearchPage] Search requested.");
        logger.debug("[SearchPage] Query=", query);

        try {
            if (!query.trim()) {
                return;
            }

            const response = await searchCatalog(query);

            setSearchResponse(response);

            logger.info("[SearchPage] Search completed.");

        } catch (error) {

            logger.error("[SearchPage] Search failed.", error);

        }
    };

    return <div>
        {/*<h1>Search</h1>*/}
        <form onSubmit={handleSearch}>

            <input
                placeholder="Search artists, albums or songs..."
                value={query}
                onChange={(e) => setQuery(e.target.value)}
            />

            <button type="submit">
                Search
            </button>

        </form>

        <h2>Artists</h2>

        {
            searchResponse.artists.length === 0
                ? <p>No artists found.</p>
                : (
                    <ul>

                        {
                            searchResponse.artists.map(artist => (

                                <li
                                    key={artist.artistId}
                                    onClick={() => navigate(`/artists/${artist.artistId}`)}
                                >
                                    {artist.name}
                                </li>

                            ))
                        }

                    </ul>
                )
        }

        <h2>Albums</h2>

        {
            searchResponse.albums.length === 0
                ? <p>No albums found.</p>
                : (
                    <ul>

                        {
                            searchResponse.albums.map(album => (

                                <li
                                    key={album.albumId}
                                    onClick={() => navigate(`/albums/${album.albumId}`)}
                                >
                                    {album.name}
                                </li>

                            ))
                        }

                    </ul>
                )
        }

        <h2>Songs</h2>

        {
            searchResponse.songs.length === 0
                ? <p>No Songs found.</p>
                : (
                    <ul>

                        {
                            searchResponse.songs.map(song => (

                                <li
                                    key={song.songId}
                                    onClick={() => navigate(`/player/${song.songId}`)}
                                >
                                    {song.title}
                                </li>

                            ))
                        }

                    </ul>
                )
        }
    </div>;
}