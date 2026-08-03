import { useParams, useNavigate } from "react-router-dom";
import { useState, useEffect } from "react";

import { getAlbum } from "../api/catalogApi";
import logger from "../utils/logger";

export default function AlbumDetails() {

    const { albumId } = useParams();

    const navigate = useNavigate();

    const [album, setAlbum] = useState(null);

    useEffect(() => {

        const fetchAlbum = async () => {

            logger.info("[AlbumDetails] Album details requested.");
            logger.debug("[AlbumDetails] albumId=", albumId);

            try {

                const response = await getAlbum(albumId);

                setAlbum(response);

                logger.info("[AlbumDetails] Album loaded successfully.");

            } catch (error) {

                logger.error("[AlbumDetails] Failed to load album.", error);

            }

        };

        fetchAlbum();

    }, [albumId]);

    useEffect(() => {

        logger.debug("[AlbumDetails] Response=", album);

    }, [album]);

    if (!album) {
        return <p>Loading...</p>;
    }

    return (

        <div>

            <h1>{album.name}</h1>

            <h3>Artists</h3>

            <ul>

                {
                    album.albumArtistResponse.map(artist => (

                        <li
                            key={artist.artistId}
                            onClick={() => navigate(`/artists/${artist.artistId}`)}
                        >
                            {artist.name}
                        </li>

                    ))
                }

            </ul>

            <h3>Songs</h3>

            <ul>

                {
                    album.songs.map(song => (

                        <li
                            key={song.songId}
                            onClick={() => navigate(`/player/${song.songId}`)}
                        >
                            {song.title}
                        </li>

                    ))
                }

            </ul>

        </div>

    );
}