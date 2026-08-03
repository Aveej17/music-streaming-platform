import axiosClient from "./axiosClient";

export async function login(request) {

    const response = await axiosClient.post("/auth/login", request);

    return response.data;
}