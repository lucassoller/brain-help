import { beforeEach, describe, expect, it } from "vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { AuthProvider, useAuth } from "../../context/AuthContext.jsx";

function PainelAuth() {
    const { medico, login, logout, setMedico } = useAuth();

    return (
        <div>
            <span data-testid="medico">{medico ? medico.nome : "nenhum"}</span>
            <button
                type="button"
                onClick={() => login({ id: 7, nome: "Dr. Lucas" }, "token-abc")}
            >
                Entrar
            </button>
            <button
                type="button"
                onClick={() => setMedico({ id: 7, nome: "Dr. Lucas Atualizado" })}
            >
                Atualizar
            </button>
            <button type="button" onClick={logout}>
                Sair
            </button>
        </div>
    );
}

describe("AuthContext", () => {
    beforeEach(() => {
        localStorage.clear();
    });

    it("hidrata medico a partir do localStorage na inicializacao", () => {
        localStorage.setItem("@brainhelp:medico", JSON.stringify({ id: 3, nome: "Dra. Carla" }));

        render(
            <AuthProvider>
                <PainelAuth />
            </AuthProvider>
        );

        expect(screen.getByTestId("medico")).toHaveTextContent("Dra. Carla");
    });

    it("persiste medico e token no localStorage ao fazer login", () => {
        render(
            <AuthProvider>
                <PainelAuth />
            </AuthProvider>
        );

        fireEvent.click(screen.getByRole("button", { name: "Entrar" }));

        expect(screen.getByTestId("medico")).toHaveTextContent("Dr. Lucas");
        expect(localStorage.getItem("@brainhelp:token")).toBe("token-abc");
        expect(JSON.parse(localStorage.getItem("@brainhelp:medico"))).toEqual({
            id: 7,
            nome: "Dr. Lucas",
        });
    });

    it("atualiza estado com setMedico", () => {
        render(
            <AuthProvider>
                <PainelAuth />
            </AuthProvider>
        );

        fireEvent.click(screen.getByRole("button", { name: "Atualizar" }));

        expect(screen.getByTestId("medico")).toHaveTextContent("Dr. Lucas Atualizado");
    });

    it("remove token e medico e limpa estado ao fazer logout", () => {
        localStorage.setItem("@brainhelp:token", "token-abc");
        localStorage.setItem("@brainhelp:medico", JSON.stringify({ id: 7, nome: "Dr. Lucas" }));

        render(
            <AuthProvider>
                <PainelAuth />
            </AuthProvider>
        );

        fireEvent.click(screen.getByRole("button", { name: "Sair" }));

        expect(screen.getByTestId("medico")).toHaveTextContent("nenhum");
        expect(localStorage.getItem("@brainhelp:token")).toBeNull();
        expect(localStorage.getItem("@brainhelp:medico")).toBeNull();
    });
});