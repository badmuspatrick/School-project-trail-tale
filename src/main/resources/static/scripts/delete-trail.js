const deleteButton = document.getElementById('delete-trail-button');
const deleteDialog = document.getElementById('delete-trail-dialog');
const cancelButton = document.getElementById('cancel-delete');

deleteButton.addEventListener('click', (e) => {
    deleteDialog.showModal();
});
deleteDialog.addEventListener('click', (e) => {
    deleteDialog.close();
});
