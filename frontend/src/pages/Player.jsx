import { useParams } from "react-router-dom";
import { useState, useEffect } from "react";

import { getSong } from "../api/catalogApi";
import { getStreamUrl } from "../api/streamApi";
import logger from "../utils/logger";

export default function Player() {

    const { songId } = useParams();

    const [song, setSong] = useState(null);

    const [streamUrl, setStreamUrl] = useState("");

    useEffect(() => {

        const fetchPlayerData = async () => {

            logger.info("[Player] Loading player.");
            logger.debug("[Player] songId={}", songId);

            try {

                const songResponse = await getSong(songId);
                logger.debug("songResponse = ", songResponse);
                setSong(songResponse);

                logger.info("[Player] Song loaded.");

                const streamResponse = await getStreamUrl(songId);

                setStreamUrl(streamResponse.streamUrl);

                logger.info("[Player] Streaming URL loaded.");

            } catch (error) {

                logger.error("[Player] Failed to load player.", error);

            }
        };

        fetchPlayerData();

    }, [songId]);

    useEffect(() => {

        logger.debug("[Player] Song=", song);
        logger.debug("[Player] Stream URL=", streamUrl);

    }, [song, streamUrl]);

    if (!song || !streamUrl) {

        return <p>Loading...</p>;

    }

    return (

        <div>

            <h1>{song.title}</h1>

            <p>
                Duration: {song.durationInSeconds} seconds
            </p>

            <audio
                controls
                autoPlay
                src={streamUrl}
            />

        </div>

    );
}