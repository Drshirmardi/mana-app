package database

import (
	"crypto/sha256"
	"fmt"
	"io"
	"os"
	"path/filepath"
)

// InitializeFromSeed installs the bundled snapshot only when no local database exists.
func InitializeFromSeed(dataDir, seedDir string) error {
	databasePath := filepath.Join(dataDir, "database", "mana.sqlite")
	if _, err := os.Stat(databasePath); err == nil {
		return nil
	} else if !os.IsNotExist(err) {
		return err
	}
	seedDatabase := filepath.Join(seedDir, "database", "mana.sqlite")
	if _, err := os.Stat(seedDatabase); os.IsNotExist(err) {
		return nil
	} else if err != nil {
		return err
	}
	entries, err := os.ReadDir(filepath.Join(seedDir, "media"))
	if err != nil {
		return err
	}
	mediaDir := filepath.Join(dataDir, "media")
	if err = os.MkdirAll(mediaDir, 0700); err != nil {
		return err
	}
	for _, entry := range entries {
		if !entry.Type().IsRegular() {
			return fmt.Errorf("unexpected seed media entry %s", entry.Name())
		}
		if err = installSeedFile(filepath.Join(seedDir, "media", entry.Name()), filepath.Join(mediaDir, entry.Name())); err != nil {
			return err
		}
	}
	if err = os.MkdirAll(filepath.Dir(databasePath), 0700); err != nil {
		return err
	}
	// Install the database last so an interrupted copy can be resumed.
	return installSeedFile(seedDatabase, databasePath)
}

func installSeedFile(source, destination string) error {
	if _, err := os.Stat(destination); err == nil {
		a, err := seedFileHash(source)
		if err != nil {
			return err
		}
		b, err := seedFileHash(destination)
		if err != nil {
			return err
		}
		if a != b {
			return fmt.Errorf("existing file differs from seed: %s", destination)
		}
		return nil
	} else if !os.IsNotExist(err) {
		return err
	}
	input, err := os.Open(source)
	if err != nil {
		return err
	}
	defer input.Close()
	temporary, err := os.CreateTemp(filepath.Dir(destination), ".mana-seed-*")
	if err != nil {
		return err
	}
	defer os.Remove(temporary.Name())
	if _, err = io.Copy(temporary, input); err == nil {
		err = temporary.Sync()
	}
	closeErr := temporary.Close()
	if err != nil {
		return err
	}
	if closeErr != nil {
		return closeErr
	}
	return os.Rename(temporary.Name(), destination)
}

func seedFileHash(path string) ([sha256.Size]byte, error) {
	var result [sha256.Size]byte
	file, err := os.Open(path)
	if err != nil {
		return result, err
	}
	defer file.Close()
	hash := sha256.New()
	if _, err = io.Copy(hash, file); err != nil {
		return result, err
	}
	copy(result[:], hash.Sum(nil))
	return result, nil
}
