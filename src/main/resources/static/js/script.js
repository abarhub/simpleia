let listeMessages = [];

async function postData(url = "", donnees = {}) {
    // Les options par défaut sont indiquées par *
    const response = await fetch(url, {
        method: "POST", // *GET, POST, PUT, DELETE, etc.
        mode: "cors", // no-cors, *cors, same-origin
        cache: "no-cache", // *default, no-cache, reload, force-cache, only-if-cached
        credentials: "same-origin", // include, *same-origin, omit
        headers: {
            "Content-Type": "application/json",
            // 'Content-Type': 'application/x-www-form-urlencoded',
        },
        redirect: "follow", // manual, *follow, error
        referrerPolicy: "no-referrer", // no-referrer, *no-referrer-when-downgrade, origin, origin-when-cross-origin, same-origin, strict-origin, strict-origin-when-cross-origin, unsafe-url
        body: JSON.stringify(donnees), // le type utilisé pour le corps doit correspondre à l'en-tête "Content-Type"
    });
    return response.json(); // transforme la réponse JSON reçue en objet JavaScript natif
}

// Fonction pour vérifier l'URL régulièrement
function pollUrl(checkUrl, actionUrl, intervalMs = 5000) {
    let intervalId;

    const promise = new Promise((resolve, reject) => {
        intervalId = setInterval(async () => {
            try {
                const response = await fetch(checkUrl);
                const result = await response.json();

                if (result === true) {
                    const actionResponse = await fetch(actionUrl);
                    const actionData = await actionResponse.json();

                    clearInterval(intervalId);
                    resolve(actionData);
                }
            } catch (error) {
                clearInterval(intervalId);
                reject(error);
            }
        }, intervalMs);
    });

    return {pollId: intervalId, result: promise};
}

function initialisteListeMessages() {
    listeMessages = [];
    $('#contenu').empty();
}

function affichageMessages(message) {
    listeMessages.push(message);
    let messageTexte = message.message;
    let classe = '';
    let classeDiv = '';
    if (message.type === 'question') {
        classe = 'question';
        classeDiv = 'div-question';
    }
    if (message.type === 'reponse') {
        classe = 'reponse';

        let reponse = marked.parse(messageTexte);
        console.log("reponse markdown -> html : ", reponse);
        const clean = DOMPurify.sanitize(reponse);
        console.log("reponse nettoye  : ", clean);
        messageTexte = clean;
    }
    $('#contenu').append(`<div class="${classeDiv}"><p class="${classe}">${messageTexte}</p></div>`);
}

function desactiveQuestion(desactive) {
    if (desactive) {
        $("#question").prop("disabled", true);
        $("#okButton").prop("disabled", true);
    } else {
        $("#question").prop("disabled", false);
        $("#okButton").prop("disabled", false);
    }
}

$(document).ready(function () {

    // alert("hello");
    initialisteListeMessages();
    $("#attente").addClass("visually-hidden");

    $("#okButton").click(function (e) {
        e.preventDefault();
        // $(this).hide();
        //alert("hello");
        var txt = $("#question").val();

        desactiveQuestion(true);
        $("#attente").removeClass("visually-hidden");

        // listeMessages.push({type:"question", message: txt});
        affichageMessages({type: "question", message: txt});

        let question={
            message: txt,
            meteo: $("#meteoCheck").prop("checked"),
            projet: $("#projetCheck").prop("checked"),
            date: $("#dateCheck").prop("checked")
        }

        postData("api/question", question).then((donnees) => {
            console.log(donnees); // Les données JSON analysées par l'appel `donnees.json()`

            if (donnees && donnees > 0) {
                // Utilisation
                const {pollId, result} = pollUrl(
                    'api/tacheTermine?id=' + donnees,
                    'api/reponse?id=' + donnees,
                    5000
                );

                // Ou pour vanilla JS lors de la fermeture de page
                window.addEventListener('beforeunload', () => {
                    clearInterval(pollId);
                });

                result.then(data => {
                    console.log('Résultat:', data);
                    $("#attente").addClass("visually-hidden");
                    if (data && !data.erreur) {
                        // listeMessages.push({type:"reponse", message: data.reponse, erreur: false});
                        // $('#reponse').text(data.reponse)
                        affichageMessages({type: "reponse", message: data.reponse, erreur: false});

                        $("#question").val('');
                        desactiveQuestion(false);

                    } else {
                        // listeMessages.push({type:"reponse", message: null, erreur: true});
                        // $('#reponse').text('erreur')
                        console.log('erreur');
                        desactiveQuestion(false);
                    }

                }).catch(error => {
                    console.error('Erreur:', error);
                    desactiveQuestion(false);
                    // listeMessages.push({type:"reponse", message: null, erreur: true});
                });
            }

        });

        return false;
    });


});

