// Avisos de sucesso/erro: fecham no botão ou quando a barra de tempo termina
document.querySelectorAll('.aviso').forEach(aviso => {
    const fechar = () => aviso.classList.add('saindo');

    aviso.querySelector('.aviso-fechar').addEventListener('click', fechar);

    aviso.addEventListener('animationend', (e) => {
        if (e.animationName === 'aviso-tempo') fechar();
        if (e.animationName === 'aviso-sair') aviso.remove();
    });
});
