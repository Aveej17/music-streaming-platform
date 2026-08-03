import { useParams } from "react-router-dom";
import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";

import logger from "../utils/logger";
import { getArtist } from "../api/catalogApi";

export default function ArtistDetails() {

    const navigate = useNavigate();
    const { artistId } = useParams();

    const [artist, setArtist] = useState(null);

    useEffect(() => {

        const fetchArtist = async () => {

            logger.info("[ArtistDetails] Artist details requested.");
            logger.debug("[ArtistDetails] artistId=", artistId);

            try {

                const response = await getArtist(artistId);

                setArtist(response);

                logger.info("[ArtistDetails] Artist loaded successfully.");

            } catch (error) {

                logger.error("[ArtistDetails] Failed to load artist.", error);

            }
        };

        fetchArtist();

    }, [artistId]);

    useEffect(() => {

        logger.debug("[ArtistDetails] Response=", artist);

    }, [artist]);

    if (!artist) {
        return <p>Loading...</p>;
    }

    return (
        <div>

            <h1>{artist.name}</h1>

            <h3>Roles</h3>

            <ul>
                {
                    artist.roles.map(role => (
                        <li key={role}>
                            {role}
                        </li>
                    ))
                }
            </ul>

            <h3>Albums</h3>

            <ul>
                {
                    artist.albums.map(album => (
                        <li
                            key={album.albumId}
                            onClick={() => navigate(`/albums/${album.albumId}`)}
                        >
                            {album.name}
                        </li>
                    ))
                }
            </ul>

        </div>
    );
}