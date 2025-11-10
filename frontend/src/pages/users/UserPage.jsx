import React, { useEffect, useState } from "react";
import { useDispatch } from "react-redux";
import { fetchUsers } from "../../redux/slices/userSlice";
import UserForm from "./UserForm";
import UserTable from "./UserTable";
import Modal from "../../shared/components/Modal";
import { PlusIcon } from '@heroicons/react/24/solid'; 

const UserPage = () => {
    const dispatch = useDispatch();
    const [selectedUser, setSelectedUser] = useState(null);
    const [isModalOpen, setIsModalOpen] = useState(false);

    useEffect(() => {
        dispatch(fetchUsers());
    }, [dispatch]);

    const openModal = (user = null) => {
        setSelectedUser(user);
        setIsModalOpen(true);
    };

    const closeModal = () => {
        setIsModalOpen(false);
        setSelectedUser(null);
    };

    return (
        <div className="p-6 relative min-h-screen">
            <h1 className="text-2xl font-bold mb-4">User Management</h1>
            <UserTable setSelectedUser={openModal} />

            <button
                onClick={() => openModal()}
                className="fixed bottom-8 right-8 w-14 h-14 bg-blue-600 hover:bg-blue-700 rounded-full flex items-center justify-center shadow-lg transition-colors"
                aria-label="Add new user"
            >
                <PlusIcon className="w-8 h-8 text-white" />
            </button>

            <Modal isOpen={isModalOpen} onClose={closeModal}>
                <UserForm
                    selectedUser={selectedUser}
                    setSelectedUser={setSelectedUser}
                    closeModal={closeModal} 
                />
            </Modal>

        </div>
    );
};

export default UserPage;