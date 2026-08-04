import axiosClient from "./axiosClient";

export async function getStreamUrl(songId) {

    const response = await axiosClient.get(
        `/stream/${songId}`
    );

    return response.data;
}