const API_BASE = "";

const $ = (id) => document.getElementById(id);

// ---------- estado em memória ----------
let itens = [];
let receitas = [];
let salgados = [];
let receitaAbertaId = null;

// ---------- utilitários ----------
function esc(valor) {
  return String(valor ?? "").replace(/[&<>"']/g, (c) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;",
  }[c]));
}

function moeda(valor, casasMax = 2) {
  return Number(valor || 0).toLocaleString("pt-BR", {
    style: "currency",
    currency: "BRL",
    minimumFractionDigits: 2,
    maximumFractionDigits: casasMax,
  });
}

function numero(valor, casasMax = 3) {
  return Number(valor || 0).toLocaleString("pt-BR", { maximumFractionDigits: casasMax });
}

function mostrarFeedback(texto, tipo = "sucesso") {
  const el = $("mensagemFeedback");
  el.textContent = texto;
  el.className = `feedback feedback--${tipo}`;
}

function limparFeedback() {
  const el = $("mensagemFeedback");
  el.textContent = "";
  el.className = "feedback";
}

async function api(caminho, metodo = "GET", corpo) {
  const opcoes = { method: metodo };
  if (corpo !== undefined) {
    opcoes.headers = { "Content-Type": "application/json" };
    opcoes.body = JSON.stringify(corpo);
  }
  const resposta = await fetch(API_BASE + caminho, opcoes);
  if (!resposta.ok) {
    let mensagem = `Erro HTTP ${resposta.status}`;
    try {
      const json = await resposta.json();
      if (json && json.erro) mensagem = json.erro;
    } catch (e) {  }
    throw new Error(mensagem);
  }
  if (resposta.status === 204) return null;
  return resposta.json();
}

function acaoDaTabela(idTabela, tratador) {
  $(idTabela).addEventListener("click", (evento) => {
    const botao = evento.target.closest("button[data-acao]");
    if (!botao) return;
    tratador(botao.dataset.acao, Number(botao.dataset.id), Number(botao.dataset.item));
  });
}

// ============================================================
// ABAS
// ============================================================
function mostrarAba(nome) {
  document.querySelectorAll(".aba").forEach((secao) => {
    secao.hidden = secao.id !== `aba-${nome}`;
  });
  document.querySelectorAll(".aba-btn").forEach((botao) => {
    botao.classList.toggle("ativa", botao.dataset.aba === nome);
  });
  limparFeedback();
  carregarTudo();
}

document.querySelectorAll(".aba-btn").forEach((botao) => {
  botao.addEventListener("click", () => mostrarAba(botao.dataset.aba));
});

async function carregarTudo() {
  try {
    [itens, receitas, salgados] = await Promise.all([
      api("/itens"), api("/receitas"), api("/salgados"),
    ]);
    renderItens();
    renderReceitas();
    renderSalgados();
    preencherSelectItens();
    preencherSelectReceitas();
    renderComposicao();
    atualizarResumoSalgado();
  } catch (erro) {
    mostrarFeedback(`Não foi possível falar com o servidor: ${erro.message}`, "erro");
  }
}

// ============================================================
// ITENS
// ============================================================
function atualizarResumoItem() {
  const qtd = Number.parseFloat($("itemQtdEmb").value);
  const preco = Number.parseFloat($("itemPrecoEmb").value);
  const un = $("itemUnidade").value;
  const el = $("resumoItem");
  if (qtd > 0 && !Number.isNaN(preco)) {
    el.innerHTML = `Preço unitário: <strong>${moeda(preco / qtd, 4)}</strong> por ${esc(un)}`;
  } else {
    el.innerHTML = "Preço unitário: <strong>—</strong>";
  }
}

function limparFormItem() {
  $("formItem").reset();
  $("itemId").value = "";
  $("tituloItem").textContent = "Novo item";
  atualizarResumoItem();
}

function renderItens() {
  const termo = $("buscaItem").value.trim().toLowerCase();
  const lista = itens.filter((i) => String(i.nome).toLowerCase().includes(termo));
  if (lista.length === 0) {
    $("tabelaItens").innerHTML = `<tr><td colspan="5" class="tabela-vazia">Nenhum item cadastrado.</td></tr>`;
    return;
  }
  $("tabelaItens").innerHTML = lista.map((i) => `
    <tr>
      <td><strong>${esc(i.nome)}</strong></td>
      <td>${numero(i.quantidadeEmbalagem)} ${esc(i.unidadeMedida)}</td>
      <td>${moeda(i.precoEmbalagem)}</td>
      <td>${moeda(i.precoUnitario, 4)} / ${esc(i.unidadeMedida)}</td>
      <td>
        <button type="button" class="btn btn--acao" data-acao="editar" data-id="${i.id}">Editar</button>
        <button type="button" class="btn btn--acao btn--perigo" data-acao="excluir" data-id="${i.id}">Excluir</button>
      </td>
    </tr>`).join("");
}

acaoDaTabela("tabelaItens", async (acao, id) => {
  const item = itens.find((i) => i.id === id);
  if (!item) return;
  if (acao === "editar") {
    $("itemId").value = item.id;
    $("itemNome").value = item.nome;
    $("itemUnidade").value = item.unidadeMedida;
    $("itemQtdEmb").value = item.quantidadeEmbalagem;
    $("itemPrecoEmb").value = item.precoEmbalagem;
    $("tituloItem").textContent = `Editando: ${item.nome}`;
    atualizarResumoItem();
    limparFeedback();
    $("itemNome").focus();
  } else if (acao === "excluir") {
    if (!confirm(`Excluir o item "${item.nome}"?`)) return;
    try {
      await api(`/itens/${id}`, "DELETE");
      mostrarFeedback("Item excluído.");
      await carregarTudo();
    } catch (erro) {
      mostrarFeedback(erro.message, "erro");
    }
  }
});

$("formItem").addEventListener("submit", async (evento) => {
  evento.preventDefault();
  limparFeedback();
  const id = $("itemId").value;
  const corpo = {
    nome: $("itemNome").value.trim(),
    unidadeMedida: $("itemUnidade").value,
    quantidadeEmbalagem: Number.parseFloat($("itemQtdEmb").value),
    precoEmbalagem: Number.parseFloat($("itemPrecoEmb").value),
  };
  try {
    await api(id ? `/itens/${id}` : "/itens", id ? "PUT" : "POST", corpo);
    mostrarFeedback(id ? "Item atualizado. Receitas e salgados foram recalculados." : "Item cadastrado.");
    limparFormItem();
    await carregarTudo();
  } catch (erro) {
    mostrarFeedback(erro.message, "erro");
  }
});

$("btnCancelarItem").addEventListener("click", () => { limparFormItem(); limparFeedback(); });
["itemQtdEmb", "itemPrecoEmb", "itemUnidade"].forEach((id) => $(id).addEventListener("input", atualizarResumoItem));
$("buscaItem").addEventListener("input", renderItens);

// ============================================================
// RECEITAS
// ============================================================
// ---------- luz, água e funcionário (campos da receita) ----------
const CAMPOS_CUSTOS_EXTRAS = {
  recTempoReceita: "tempoReceitaMin",
  recTempoPreparo: "tempoPreparoMin",
  recPotencia: "potenciaAparelhoW",
  recTempoAparelho: "tempoUsoAparelhoMin",
  recTarifaKwh: "tarifaKwh",
  recAguaLitros: "quantidadeAguaLitros",
  recTempoLimpeza: "tempoLimpezaMin",
  recTarifaAgua: "tarifaAguaM3",
  recValorHora: "valorHoraMaoDeObra",
};

// campo em branco vira 0 (assim dá para "apagar" um valor)
function lerCustosExtras() {
  const dados = {};
  for (const [idCampo, nomeApi] of Object.entries(CAMPOS_CUSTOS_EXTRAS)) {
    const numeroLido = Number.parseFloat($(idCampo).value);
    dados[nomeApi] = Number.isNaN(numeroLido) ? 0 : numeroLido;
  }
  return dados;
}

function preencherCustosExtras(receita) {
  let algumPreenchido = false;
  for (const [idCampo, nomeApi] of Object.entries(CAMPOS_CUSTOS_EXTRAS)) {
    const valor = receita[nomeApi];
    $(idCampo).value = valor === null || valor === undefined ? "" : valor;
    if (valor) algumPreenchido = true;
  }
  $("blocoCustosExtras").open = algumPreenchido;
}

function limparFormReceita() {
  $("formReceita").reset();
  $("receitaId").value = "";
  $("tituloReceita").textContent = "Nova receita";
}

function renderReceitas() {
  if (receitas.length === 0) {
    $("tabelaReceitas").innerHTML = `<tr><td colspan="6" class="tabela-vazia">Nenhuma receita cadastrada.</td></tr>`;
    return;
  }
  $("tabelaReceitas").innerHTML = receitas.map((r) => `
    <tr>
      <td><strong>${esc(r.nome)}</strong></td>
      <td>${r.rendimento} un</td>
      <td>${moeda(r.custoTotal)}</td>
      <td>${moeda(r.custoPorUnidade, 4)}</td>
      <td><strong>${moeda(r.custoProducaoTotal)}</strong></td>
      <td>
        <button type="button" class="btn btn--acao" data-acao="ingredientes" data-id="${r.id}">Ingredientes</button>
        <button type="button" class="btn btn--acao" data-acao="editar" data-id="${r.id}">Editar</button>
        <button type="button" class="btn btn--acao btn--perigo" data-acao="excluir" data-id="${r.id}">Excluir</button>
      </td>
    </tr>`).join("");
}

acaoDaTabela("tabelaReceitas", async (acao, id) => {
  const receita = receitas.find((r) => r.id === id);
  if (!receita) return;
  if (acao === "ingredientes") {
    receitaAbertaId = id;
    renderComposicao();
    $("painelComposicao").scrollIntoView({ behavior: "smooth" });
  } else if (acao === "editar") {
    $("receitaId").value = receita.id;
    $("receitaNome").value = receita.nome;
    $("receitaRendimento").value = receita.rendimento;
    preencherCustosExtras(receita);
    $("tituloReceita").textContent = `Editando: ${receita.nome}`;
    limparFeedback();
    $("receitaNome").focus();
  } else if (acao === "excluir") {
    if (!confirm(`Excluir a receita "${receita.nome}"?`)) return;
    try {
      await api(`/receitas/${id}`, "DELETE");
      if (receitaAbertaId === id) receitaAbertaId = null;
      mostrarFeedback("Receita excluída.");
      await carregarTudo();
    } catch (erro) {
      mostrarFeedback(erro.message, "erro");
    }
  }
});

$("formReceita").addEventListener("submit", async (evento) => {
  evento.preventDefault();
  limparFeedback();
  const id = $("receitaId").value;
  const corpo = {
    nome: $("receitaNome").value.trim(),
    rendimento: Number.parseInt($("receitaRendimento").value, 10),
    ...lerCustosExtras(),
  };
  try {
    const salva = await api(id ? `/receitas/${id}` : "/receitas", id ? "PUT" : "POST", corpo);
    limparFormReceita();
    if (!id) {
      receitaAbertaId = salva.id;
      mostrarFeedback("Receita criada! Agora adicione os ingredientes dela abaixo.");
    } else {
      mostrarFeedback("Receita atualizada.");
    }
    await carregarTudo();
    if (!id) $("painelComposicao").scrollIntoView({ behavior: "smooth" });
  } catch (erro) {
    mostrarFeedback(erro.message, "erro");
  }
});

$("btnCancelarReceita").addEventListener("click", () => { limparFormReceita(); limparFeedback(); });

// ---------- composição da receita (tabela Compõe) ----------
function preencherSelectItens() {
  const select = $("compItem");
  const atual = select.value;
  select.innerHTML = `<option value="" disabled selected>Selecione...</option>` +
    itens.map((i) => `<option value="${i.id}">${esc(i.nome)} (${esc(i.unidadeMedida)})</option>`).join("");
  if (atual && itens.some((i) => String(i.id) === atual)) select.value = atual;
  atualizarLabelComposicao();
}

function atualizarLabelComposicao() {
  const item = itens.find((i) => String(i.id) === $("compItem").value);
  $("labelCompQtd").textContent = item
    ? `Quantidade usada na receita (${item.unidadeMedida})`
    : "Quantidade usada na receita";
}

$("compItem").addEventListener("change", atualizarLabelComposicao);

function renderComposicao() {
  const receita = receitas.find((r) => r.id === receitaAbertaId);
  if (!receita) {
    receitaAbertaId = null;
    $("painelComposicao").hidden = true;
    return;
  }
  $("painelComposicao").hidden = false;
  $("tituloComposicao").textContent =
    `Ingredientes de "${receita.nome}" — custo total ${moeda(receita.custoTotal)} (${moeda(receita.custoPorUnidade, 4)} por salgado)`;

  $("resumoCustosReceita").innerHTML =
    `Ingredientes: <strong>${moeda(receita.custoTotal)}</strong> · ` +
    `Luz: <strong>${moeda(receita.custoLuz)}</strong> · ` +
    `Água: <strong>${moeda(receita.custoAgua)}</strong> · ` +
    `Funcionário: <strong>${moeda(receita.custoFuncionario)}</strong><br>` +
    `Custo de produção da receita: <strong>${moeda(receita.custoProducaoTotal)}</strong> · ` +
    `por salgado: <strong>${moeda(receita.custoProducaoPorUnidade, 4)}</strong>`;

  if (receita.ingredientes.length === 0) {
    $("tabelaComposicao").innerHTML = `<tr><td colspan="5" class="tabela-vazia">Nenhum ingrediente nesta receita ainda.</td></tr>`;
    return;
  }
  $("tabelaComposicao").innerHTML = receita.ingredientes.map((c) => `
    <tr>
      <td><strong>${esc(c.nomeItem)}</strong></td>
      <td>${numero(c.quantidadeUsada)} ${esc(c.unidadeMedida)}</td>
      <td>${moeda(c.precoUnitario, 4)} / ${esc(c.unidadeMedida)}</td>
      <td>${moeda(c.custo)}</td>
      <td>
        <button type="button" class="btn btn--acao btn--perigo" data-acao="remover" data-item="${c.itemId}">Remover</button>
      </td>
    </tr>`).join("");
}

acaoDaTabela("tabelaComposicao", async (acao, id, itemId) => {
  if (acao !== "remover") return;
  try {
    await api(`/receitas/${receitaAbertaId}/itens/${itemId}`, "DELETE");
    mostrarFeedback("Ingrediente removido da receita.");
    await carregarTudo();
  } catch (erro) {
    mostrarFeedback(erro.message, "erro");
  }
});

$("formComposicao").addEventListener("submit", async (evento) => {
  evento.preventDefault();
  limparFeedback();
  const corpo = {
    itemId: Number.parseInt($("compItem").value, 10),
    quantidadeUsada: Number.parseFloat($("compQtd").value),
  };
  try {
    await api(`/receitas/${receitaAbertaId}/itens`, "POST", corpo);
    mostrarFeedback("Receita atualizada. Custos recalculados.");
    $("compQtd").value = "";
    await carregarTudo();
  } catch (erro) {
    mostrarFeedback(erro.message, "erro");
  }
});

$("btnFecharComposicao").addEventListener("click", () => {
  receitaAbertaId = null;
  $("painelComposicao").hidden = true;
});

// ============================================================
// SALGADOS
// ============================================================
function preencherSelectReceitas() {
  const select = $("salgadoReceita");
  const atual = select.value;
  select.innerHTML = `<option value="" disabled selected>Selecione...</option>` +
    receitas.map((r) => `<option value="${r.id}">${esc(r.nome)} (rende ${r.rendimento})</option>`).join("");
  if (atual && receitas.some((r) => String(r.id) === atual)) select.value = atual;
}

function atualizarResumoSalgado() {
  const receita = receitas.find((r) => String(r.id) === $("salgadoReceita").value);
  const margem = Number.parseFloat($("salgadoMargem").value);
  const el = $("resumoSalgado");
  if (!receita) {
    el.textContent = "Escolha a receita para ver o custo e o preço.";
    return;
  }
  const custo = receita.rendimento > 0 ? receita.custoTotal / receita.rendimento : 0;
  if (Number.isNaN(margem)) {
    el.innerHTML = `Custo por salgado: <strong>${moeda(custo, 4)}</strong>`;
    return;
  }
  const preco = custo * (1 + margem / 100);
  let texto = `Custo por salgado: <strong>${moeda(custo, 4)}</strong><br>` +
    `Preço de venda: <strong>${moeda(preco)}</strong> · Lucro: <strong>${moeda(preco - custo)}</strong>`;

  // com luz, água e funcionário (fórmula da planilha: preço = custo / (1 - margem))
  const completo = receita.custoProducaoPorUnidade || 0;
  if (completo > 0) {
    texto += `<br>Custo com luz, água e funcionário: <strong>${moeda(completo, 4)}</strong>`;
    if (margem < 100) {
      const sugerido = Math.round((completo / (1 - margem / 100)) * 100) / 100; // arredonda em centavos, como o servidor
      texto += ` · Preço sugerido: <strong>${moeda(sugerido)}</strong> · Lucro: <strong>${moeda(sugerido - completo)}</strong>`;
    }
  }
  el.innerHTML = texto;
}

function limparFormSalgado() {
  $("formSalgado").reset();
  $("salgadoId").value = "";
  $("tituloSalgado").textContent = "Novo salgado";
  atualizarResumoSalgado();
}

function renderSalgados() {
  const termo = $("buscaSalgado").value.trim().toLowerCase();
  const lista = salgados.filter((s) =>
    String(s.nome).toLowerCase().includes(termo) || String(s.nomeReceita).toLowerCase().includes(termo));
  if (lista.length === 0) {
    $("tabelaSalgados").innerHTML = `<tr><td colspan="9" class="tabela-vazia">Nenhum salgado cadastrado.</td></tr>`;
    return;
  }
  $("tabelaSalgados").innerHTML = lista.map((s) => `
    <tr>
      <td><strong>${esc(s.nome)}</strong></td>
      <td>${esc(s.nomeReceita)}</td>
      <td>${moeda(s.custoUnitario, 4)}</td>
      <td>${numero(s.margemLucro, 2)}%</td>
      <td><strong>${moeda(s.precoVenda)}</strong></td>
      <td class="${s.lucroUnitario >= 0 ? "lucro-positivo" : "lucro-negativo"}">${moeda(s.lucroUnitario)}</td>
      <td>${moeda(s.custoCompletoUnitario, 4)}</td>
      <td>${s.precoSugerido > 0
        ? `<strong>${moeda(s.precoSugerido)}</strong> <small>(lucro ${moeda(s.lucroSugerido)})</small>`
        : "—"}</td>
      <td>
        <button type="button" class="btn btn--acao" data-acao="editar" data-id="${s.id}">Editar</button>
        <button type="button" class="btn btn--acao btn--perigo" data-acao="excluir" data-id="${s.id}">Excluir</button>
      </td>
    </tr>`).join("");
}

acaoDaTabela("tabelaSalgados", async (acao, id) => {
  const salgado = salgados.find((s) => s.id === id);
  if (!salgado) return;
  if (acao === "editar") {
    $("salgadoId").value = salgado.id;
    $("salgadoNome").value = salgado.nome;
    $("salgadoReceita").value = String(salgado.receitaId);
    $("salgadoMargem").value = salgado.margemLucro;
    $("tituloSalgado").textContent = `Editando: ${salgado.nome}`;
    atualizarResumoSalgado();
    limparFeedback();
    $("salgadoNome").focus();
  } else if (acao === "excluir") {
    if (!confirm(`Excluir o salgado "${salgado.nome}"?`)) return;
    try {
      await api(`/salgados/${id}`, "DELETE");
      mostrarFeedback("Salgado excluído.");
      await carregarTudo();
    } catch (erro) {
      mostrarFeedback(erro.message, "erro");
    }
  }
});

$("formSalgado").addEventListener("submit", async (evento) => {
  evento.preventDefault();
  limparFeedback();
  const id = $("salgadoId").value;
  const corpo = {
    nome: $("salgadoNome").value.trim(),
    receitaId: Number.parseInt($("salgadoReceita").value, 10),
    margemLucro: Number.parseFloat($("salgadoMargem").value),
  };
  try {
    await api(id ? `/salgados/${id}` : "/salgados", id ? "PUT" : "POST", corpo);
    mostrarFeedback(id ? "Salgado atualizado." : "Salgado cadastrado.");
    limparFormSalgado();
    await carregarTudo();
  } catch (erro) {
    mostrarFeedback(erro.message, "erro");
  }
});

$("btnCancelarSalgado").addEventListener("click", () => { limparFormSalgado(); limparFeedback(); });
$("salgadoReceita").addEventListener("change", atualizarResumoSalgado);
$("salgadoMargem").addEventListener("input", atualizarResumoSalgado);
$("buscaSalgado").addEventListener("input", renderSalgados);

// ---------- início ----------
atualizarResumoItem();
carregarTudo();
