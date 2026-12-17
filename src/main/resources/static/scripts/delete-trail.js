const deleteButton = document.getElementById('delete-trail-button');
const deleteDialog = document.getElementById('delete-trail-dialog');
const cancelButton = document.getElementById('cancel-delete');

deleteButton.addEventListener('click', (e) => {
    deleteDialog.showModal();
});
cancelButton.addEventListener('click', (e) => {
    deleteDialog.close();
});
