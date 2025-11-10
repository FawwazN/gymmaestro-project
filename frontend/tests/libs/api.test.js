import { describe, it, expect, vi } from "vitest";
import axios from "axios";
import httpClient from "../../src/libs/api";

vi.mock("axios");

describe("httpClient", () => {
    it("should include 'ngrok-skip-browser-warning' header in requests", async () => {
        const mockRequest = {
            baseURL: "/api",
            withCredentials: true,
            headers: {
                "ngrok-skip-browser-warning": "true",
                "Content-Type": "application/json",
            },
        };

        axios.create.mockReturnValue({
            interceptors: {
                request: { use: vi.fn() },
                response: { use: vi.fn() },
            },
            defaults: mockRequest,
        });

        const client = httpClient;
        expect(client.defaults.headers["ngrok-skip-browser-warning"]).toBe("true");
    });
});