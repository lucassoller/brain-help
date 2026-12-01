import React from 'react';
import {Route, BrowserRouter, Routes} from 'react-router-dom';

import TelaInicial from './pages/tela-inicial/TelaInicial.jsx';
import Login from "./pages/login/Login.jsx";
import Cadastro from "./pages/cadastro/Cadastro.jsx";
import Home from "./pages/home/Home.jsx";
import RecuperarSenha from "./pages/senha/RecuperarSenha.jsx";
import RedefinirSenha from "./pages/senha/RedefinirSenha.jsx";

function App() {
    return (
        <BrowserRouter>
            <Routes>

                <Route path="/" element={<TelaInicial />} />
                <Route path="/login" element={<Login />} />
                <Route path="/cadastro" element={<Cadastro />} />

                <Route path="/home/meus-dependentes" element={<Home />} />
                <Route path="/home/vincular-dependentes" element={<Home />} />
                <Route path="/home/meu-perfil" element={<Home />} />
                <Route path="/home/alterar-senha" element={<Home />} />
                <Route path="/home/dependente/:id" element={<Home />} />

                <Route path="/recuperar-senha" element={<RecuperarSenha />} />
                <Route path="/redefinir-senha" element={<RedefinirSenha />} />
            </Routes>
        </BrowserRouter>
    );
}

export default App;

/*

            <Route path="/email" element={<Email />} />
            <Route path="/recuperarSenha/:url" element={<RecuperarSenha />} />
            <Route path="/esquecer" element={<EsquecerSenha />} />
            <Route path="/404" element={<NotFound />} />
            <Route path="*" element={<Navigate to="/404" replace />} />

            <Route path="/cadastro-inicial" element={<CadastroInicial />} />
            <Route path="/homepage" element={<TelaInicial />} />


*/