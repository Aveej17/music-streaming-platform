import axiosClient from "./axiosClient";

export async function searchCatalog(query) {

    const response = await axiosClient.get("/catalog/search", {
        params: {
            query
        }
    });

    return response.data;
}

export async function getArtist(artistId) {

    const response = await axiosClient.get(
        `/catalog/artists/${artistId}`
    );

    return response.data;
}

export async function getAlbum(albumId) {

    const response = await axiosClient.get(
        `/catalog/albums/${albumId}`
    );

    return response.data;
}

export async function getSong(songId) {

    const response = await axiosClient.get(
    `/catalog/songs/${songId}`
    );

    return response.data;
};