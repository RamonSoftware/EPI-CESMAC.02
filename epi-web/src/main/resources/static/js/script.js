/**
 * Sistema de Ficha EPI - Scripts Interativos Frontend
 */

document.addEventListener("DOMContentLoaded", () => {
    // 1. Inicializar DatePicker Flatpickr com idioma Português
    if (typeof flatpickr !== "undefined") {
        flatpickr(".datepicker", {
            dateFormat: "d/m/Y",
            locale: "pt",
            allowInput: true,
            disableMobile: false
        });
    }

    // 2. Auto-fechar alertas de sucesso após 5 segundos
    const alerta = document.querySelector(".alert-success");
    if (alerta) {
        setTimeout(() => {
            alerta.style.transition = "opacity 0.5s ease, transform 0.5s ease";
            alerta.style.opacity = "0";
            alerta.style.transform = "translateY(-10px)";
            setTimeout(() => alerta.remove(), 500);
        }, 5000);
    }

    // 3. Filtro dinâmico em tempo real na tabela de listagem
    const inputFiltro = document.getElementById("filtroTabela");
    if (inputFiltro) {
        inputFiltro.addEventListener("input", (e) => {
            const termo = e.target.value.toLowerCase().trim();
            const linhas = document.querySelectorAll("#tabelaFichas tbody tr");

            linhas.forEach((linha) => {
                const textoLinha = linha.innerText.toLowerCase();
                linha.style.display = textoLinha.includes(termo) ? "" : "none";
            });
        });
    }

    // 4. Sugestão automática da validade conforme validade_padrao_meses do EPI selecionado
    const selectEquipamento = document.getElementById("equipamentoId");
    const inputEntrega = document.getElementById("dataEntrega");
    const inputValidade = document.getElementById("validade");

    function sugerirValidade() {
        if (!selectEquipamento || !inputEntrega || !inputValidade) return;
        const opcao = selectEquipamento.options[selectEquipamento.selectedIndex];
        const meses = parseInt(opcao?.getAttribute("data-validade-meses") || "0", 10);
        const entregaStr = inputEntrega.value.trim();
        if (!meses || !entregaStr) return;

        const partes = entregaStr.split("/");
        if (partes.length !== 3) return;
        const dia = parseInt(partes[0], 10);
        const mes = parseInt(partes[1], 10) - 1;
        const ano = parseInt(partes[2], 10);
        const data = new Date(ano, mes, dia);
        if (Number.isNaN(data.getTime())) return;

        data.setMonth(data.getMonth() + meses);
        const dd = String(data.getDate()).padStart(2, "0");
        const mm = String(data.getMonth() + 1).padStart(2, "0");
        const yyyy = data.getFullYear();
        const formatada = `${dd}/${mm}/${yyyy}`;

        if (inputValidade._flatpickr) {
            inputValidade._flatpickr.setDate(formatada, true, "d/m/Y");
        } else {
            inputValidade.value = formatada;
        }
    }

    if (selectEquipamento && inputEntrega && inputValidade) {
        selectEquipamento.addEventListener("change", sugerirValidade);
        inputEntrega.addEventListener("change", () => {
            if (!inputValidade.value.trim()) {
                sugerirValidade();
            }
        });
    }

    // 5. Destacar link ativo no menu de navegação
    const currentPath = window.location.pathname;
    const navLinks = document.querySelectorAll("nav a");
    navLinks.forEach(link => {
        const href = link.getAttribute("href");
        if (href === currentPath || (href !== "/" && href !== "/fichas" && currentPath.startsWith(href))) {
            link.classList.add("active");
        }
    });
});

/**
 * Confirmação de exclusão de ficha
 */
function confirmarExclusao(colaborador) {
    const nome = colaborador ? `do colaborador "${colaborador}"` : "esta ficha";
    return confirm(`Tem certeza que deseja excluir a ficha de EPI ${nome}?\nEssa ação não poderá ser desfeita.`);
}

/**
 * Validação amigável ao salvar ficha
 */
function confirmarEnvio() {
    const colaboradorId = document.getElementById("colaboradorId")?.value;
    const equipamentoId = document.getElementById("equipamentoId")?.value;
    const dataEntrega = document.getElementById("dataEntrega")?.value.trim();
    const validade = document.getElementById("validade")?.value.trim();

    if (!colaboradorId) {
        alert("Por favor, selecione o colaborador.");
        return false;
    }

    if (!equipamentoId) {
        alert("Por favor, selecione o Equipamento de Proteção Individual (EPI).");
        return false;
    }

    if (!dataEntrega || !validade) {
        alert("Por favor, informe as datas de entrega e validade.");
        return false;
    }

    return true;
}
