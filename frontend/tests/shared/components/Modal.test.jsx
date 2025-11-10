import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import Modal from '../../../src/shared/components/Modal';
import { act } from '@testing-library/react';

describe('Modal', () => {
    beforeEach(() => {
        vi.useFakeTimers();
    });

    afterEach(() => {
        vi.clearAllTimers();
        vi.useRealTimers(); 
    });

    it('renders nothing when closed', () => {
        const { container } = render(<Modal isOpen={false} onClose={() => {}} />);
        expect(container).toBeEmptyDOMElement();
    });

    it('renders content when open', () => {
        render(
            <Modal isOpen={true} onClose={() => {}}>
                <div>Modal content</div>
            </Modal>
        );
        expect(screen.getByText('Modal content')).toBeInTheDocument();
    });

    it('calls onClose when backdrop is clicked', () => {
        const onClose = vi.fn();
        render(
            <Modal isOpen={true} onClose={onClose}>
                <div>Modal content</div>
            </Modal>
        );
        
        fireEvent.click(screen.getByTestId('modal-backdrop'));
        expect(onClose).toHaveBeenCalled();
    });

    it('animates out before unmounting', async () => {
        const { rerender, container } = render(
            <Modal isOpen={true} onClose={() => {}}>
                <div>Modal content</div>
            </Modal>
        );

        rerender(
            <Modal isOpen={false} onClose={() => {}}>
                <div>Modal content</div>
            </Modal>
        );

        expect(container.firstChild).toBeInTheDocument();
        
        act(() => {
            vi.advanceTimersByTime(300);
        });

        expect(container).toBeEmptyDOMElement();
    });
});