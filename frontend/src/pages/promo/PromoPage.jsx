import React, { useEffect, useState } from "react";
import { useDispatch } from "react-redux";
import { fetchPromos } from "../../redux/slices/promoSlice";
import PromoForm from "./PromoForm";
import PromoTable from "./PromoTable";
import { PlusIcon } from "@heroicons/react/24/solid";
import Modal from "../../shared/components/Modal";

const PromoPage = () => {
    const dispatch = useDispatch();
    const [selectedPromo, setSelectedPromo] = useState(null);
    const [isModalOpen, setIsModalOpen] = useState(false);

    useEffect(() => {
        dispatch(fetchPromos()); 
    }, [dispatch]);

    const openModal = (promo = null) => {
        setSelectedPromo(promo);
        setIsModalOpen(true);
    };

    const closeModal = () => {
        setIsModalOpen(false);
        setSelectedPromo(null);
    };

    return (
        <div className="p-6 relative min-h-screen">
            <h1 className="text-2xl font-bold mb-4">Promo Management</h1>

            <PromoTable setSelectedPromo={openModal} />

            <button
                onClick={() => openModal()}
                className="fixed bottom-8 right-8 w-14 h-14 bg-blue-600 hover:bg-blue-700 rounded-full flex items-center justify-center shadow-lg transition-colors"
                aria-label="Add new promo"
            >
                <PlusIcon className="w-8 h-8 text-white" />
            </button>

            <Modal isOpen={isModalOpen} onClose={closeModal}>
                <PromoForm
                    existingPromo={selectedPromo}
                    setSelectedPromo={setSelectedPromo}
                    closeModal={closeModal}
                />
            </Modal>
        </div>
    );
};

export default PromoPage;
