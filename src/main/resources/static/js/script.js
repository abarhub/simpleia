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

$(document).ready(function () {

    // alert("hello");

    $("#okButton").click(function (e) {
        e.preventDefault();
        // $(this).hide();
        //alert("hello");
        var txt = $("#question").val();
        postData("api/question", {message: txt}).then((donnees) => {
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
                    if (data && !data.erreur) {
                        $('#reponse').text(data.reponse)
                    } else {
                        $('#reponse').text('erreur')
                    }

                }).catch(error => {
                    console.error('Erreur:', error);
                });
            }

        });

        return false;
    });


});

