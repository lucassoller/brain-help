import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import api from "../../api/api.js";

function getRequestFulfilledHandler() {
    return api.interceptors.request.handlers[0].fulfilled;
}

function getResponseRejectedHandler() {
    return api.interceptors.response.handlers[0].rejected;
}

describe("api (Axios)", () => {
    const originalLocation = window.location;

    beforeEach(() => {
        localStorage.clear();

        Object.defineProperty(window, "location", {
            writable: true,
            value: { pathname: "/pacientes", href: "http://localhost/pacientes" },
        });
    });

    afterEach(() => {
        Object.defineProperty(window, "location", {
            writable: true,
            value: originalLocation,
        });
        vi.restoreAllMocks();
    });

    it("injeta Authorization Bearer quando existe token no localStorage", () => {
        localStorage.setItem("@brainhelp:token", "jwt-123");
        const handler = getRequestFulfilledHandler();

        const config = handler({ headers: {} });

        expect(config.headers.Authorization).toBe("Bearer jwt-123");
    });

    it("nao define Authorization quando nao existe token", () => {
        const handler = getRequestFulfilledHandler();

        const config = handler({ headers: {} });

        expect(config.headers.Authorization).toBeUndefined();
    });

    it("retorna response intacta no caminho de sucesso", () => {
        const handler = api.interceptors.response.handlers[0].fulfilled;
        const response = { status: 200, data: { ok: true } };

        expect(handler(response)).toBe(response);
    });

    it("limpa token e medico e redireciona para /login em erro 401 fora de /login", async () => {
        localStorage.setItem("@brainhelp:token", "jwt-123");
        localStorage.setItem("@brainhelp:medico", JSON.stringify({ id: 1, nome: "Ana" }));

        const rejectHandler = getResponseRejectedHandler();
        const error = { response: { status: 401 } };

        await expect(rejectHandler(error)).rejects.toBe(error);

        expect(localStorage.getItem("@brainhelp:token")).toBeNull();
        expect(localStorage.getItem("@brainhelp:medico")).toBeNull();
        expect(window.location.href).toBe("/login");
    });

    it("limpa storage no 401 mas nao sobrescreve location.href se ja estiver em /login", async () => {
        window.location.pathname = "/login";
        window.location.href = "http://localhost/login";
        localStorage.setItem("@brainhelp:token", "jwt-123");
        localStorage.setItem("@brainhelp:medico", JSON.stringify({ id: 1 }));

        const rejectHandler = getResponseRejectedHandler();
        const error = { response: { status: 401 } };

        await expect(rejectHandler(error)).rejects.toBe(error);

        expect(localStorage.getItem("@brainhelp:token")).toBeNull();
        expect(localStorage.getItem("@brainhelp:medico")).toBeNull();
        expect(window.location.href).toBe("http://localhost/login");
    });

    it("nao limpa storage nem redireciona em erros diferentes de 401", async () => {
        localStorage.setItem("@brainhelp:token", "jwt-123");
        const rejectHandler = getResponseRejectedHandler();
        const error = { response: { status: 403 } };

        await expect(rejectHandler(error)).rejects.toBe(error);

        expect(localStorage.getItem("@brainhelp:token")).toBe("jwt-123");
        expect(window.location.href).toBe("http://localhost/pacientes");
    });
});